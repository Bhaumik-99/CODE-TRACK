from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session
from datetime import datetime, date, timedelta
from typing import Optional, List

from database import get_db
from models import User, Problem, UserProblem, RevisionSchedule
from schemas import (
    ProblemListResponse, ProblemDetailResponse, UserProblemStatus,
    NotesUpdate, RevisionItemResponse
)
from auth import get_current_user

router = APIRouter(prefix="/api/problems", tags=["Problems"])


@router.get("", response_model=List[ProblemListResponse])
def list_problems(
    topic: Optional[str] = Query(None, description="Filter by topic"),
    difficulty: Optional[str] = Query(None, description="Filter by difficulty"),
    search: Optional[str] = Query(None, description="Search by title"),
    bookmarked: Optional[bool] = Query(None, description="Filter bookmarked only"),
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """List all problems with optional filters. Includes user's solved/bookmarked status."""
    query = db.query(Problem)

    if topic:
        query = query.filter(Problem.topic == topic)
    if difficulty:
        query = query.filter(Problem.difficulty == difficulty)
    if search:
        query = query.filter(Problem.title.ilike(f"%{search}%"))

    problems = query.order_by(Problem.topic, Problem.id).all()

    result = []
    for problem in problems:
        user_problem = db.query(UserProblem).filter(
            UserProblem.user_id == current_user.id,
            UserProblem.problem_id == problem.id
        ).first()

        solved = user_problem.solved if user_problem else False
        bookmarked_status = user_problem.bookmarked if user_problem else False

        if bookmarked is not None and bookmarked and not bookmarked_status:
            continue

        result.append(ProblemListResponse(
            id=problem.id,
            title=problem.title,
            difficulty=problem.difficulty,
            topic=problem.topic,
            solved=solved,
            bookmarked=bookmarked_status
        ))

    return result


@router.get("/{problem_id}", response_model=ProblemDetailResponse)
def get_problem(
    problem_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Get problem details with user's status and revision schedule."""
    problem = db.query(Problem).filter(Problem.id == problem_id).first()
    if not problem:
        raise HTTPException(status_code=404, detail="Problem not found")

    # Get user's status for this problem
    user_problem = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.problem_id == problem.id
    ).first()

    user_status = None
    if user_problem:
        user_status = UserProblemStatus(
            solved=user_problem.solved,
            bookmarked=user_problem.bookmarked,
            notes=user_problem.notes or "",
            last_attempted=user_problem.last_attempted,
            solved_at=user_problem.solved_at
        )

    # Get revision schedule
    revisions = db.query(RevisionSchedule).filter(
        RevisionSchedule.user_id == current_user.id,
        RevisionSchedule.problem_id == problem.id
    ).order_by(RevisionSchedule.revision_date).all()

    revision_items = [
        RevisionItemResponse(
            id=r.id,
            problem_id=problem.id,
            problem_title=problem.title,
            problem_topic=problem.topic,
            problem_difficulty=problem.difficulty,
            revision_date=r.revision_date,
            completed=r.completed
        )
        for r in revisions
    ]

    return ProblemDetailResponse(
        id=problem.id,
        title=problem.title,
        difficulty=problem.difficulty,
        topic=problem.topic,
        description=problem.description,
        link=problem.link,
        user_status=user_status,
        revision_schedule=revision_items
    )


@router.post("/{problem_id}/solve", status_code=status.HTTP_200_OK)
def solve_problem(
    problem_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Mark a problem as solved and create spaced-repetition revision schedule."""
    problem = db.query(Problem).filter(Problem.id == problem_id).first()
    if not problem:
        raise HTTPException(status_code=404, detail="Problem not found")

    # Get or create UserProblem record
    user_problem = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.problem_id == problem_id
    ).first()

    now = datetime.utcnow()

    if user_problem:
        user_problem.solved = True
        user_problem.solved_at = now
        user_problem.last_attempted = now
    else:
        user_problem = UserProblem(
            user_id=current_user.id,
            problem_id=problem_id,
            solved=True,
            solved_at=now,
            last_attempted=now
        )
        db.add(user_problem)

    # Remove any existing uncompleted revisions for this problem
    db.query(RevisionSchedule).filter(
        RevisionSchedule.user_id == current_user.id,
        RevisionSchedule.problem_id == problem_id,
        RevisionSchedule.completed == False
    ).delete()

    # Create spaced-repetition revision schedule: Day +1, +3, +7, +14
    today = date.today()
    intervals = [1, 3, 7, 14]
    for days in intervals:
        revision = RevisionSchedule(
            user_id=current_user.id,
            problem_id=problem_id,
            revision_date=today + timedelta(days=days),
            completed=False
        )
        db.add(revision)

    db.commit()
    return {"message": "Problem marked as solved. Revision schedule created."}


@router.post("/{problem_id}/unsolve", status_code=status.HTTP_200_OK)
def unsolve_problem(
    problem_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Unmark a problem as solved and remove pending revisions."""
    user_problem = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.problem_id == problem_id
    ).first()

    if user_problem:
        user_problem.solved = False
        user_problem.solved_at = None

    # Remove all uncompleted revisions
    db.query(RevisionSchedule).filter(
        RevisionSchedule.user_id == current_user.id,
        RevisionSchedule.problem_id == problem_id,
        RevisionSchedule.completed == False
    ).delete()

    db.commit()
    return {"message": "Problem unmarked. Pending revisions removed."}


@router.post("/{problem_id}/bookmark", status_code=status.HTTP_200_OK)
def toggle_bookmark(
    problem_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Toggle bookmark status for a problem."""
    problem = db.query(Problem).filter(Problem.id == problem_id).first()
    if not problem:
        raise HTTPException(status_code=404, detail="Problem not found")

    user_problem = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.problem_id == problem_id
    ).first()

    if user_problem:
        user_problem.bookmarked = not user_problem.bookmarked
    else:
        user_problem = UserProblem(
            user_id=current_user.id,
            problem_id=problem_id,
            bookmarked=True
        )
        db.add(user_problem)

    db.commit()
    return {"bookmarked": user_problem.bookmarked}


@router.put("/{problem_id}/notes", status_code=status.HTTP_200_OK)
def update_notes(
    problem_id: int,
    notes_data: NotesUpdate,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Update user's notes for a problem."""
    problem = db.query(Problem).filter(Problem.id == problem_id).first()
    if not problem:
        raise HTTPException(status_code=404, detail="Problem not found")

    user_problem = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.problem_id == problem_id
    ).first()

    if user_problem:
        user_problem.notes = notes_data.notes
        user_problem.last_attempted = datetime.utcnow()
    else:
        user_problem = UserProblem(
            user_id=current_user.id,
            problem_id=problem_id,
            notes=notes_data.notes,
            last_attempted=datetime.utcnow()
        )
        db.add(user_problem)

    db.commit()
    return {"message": "Notes updated"}
