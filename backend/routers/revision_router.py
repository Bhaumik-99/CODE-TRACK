from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from datetime import date

from database import get_db
from models import User, Problem, RevisionSchedule
from schemas import RevisionItemResponse, RevisionTodayResponse
from auth import get_current_user

router = APIRouter(prefix="/api/revisions", tags=["Revisions"])


@router.get("/today", response_model=RevisionTodayResponse)
def get_today_revisions(
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Get all revision items due today or earlier (not yet completed)."""
    today = date.today()

    revisions = (
        db.query(RevisionSchedule)
        .filter(
            RevisionSchedule.user_id == current_user.id,
            RevisionSchedule.revision_date <= today,
            RevisionSchedule.completed == False
        )
        .order_by(RevisionSchedule.revision_date)
        .all()
    )

    revision_items = []
    for r in revisions:
        problem = db.query(Problem).filter(Problem.id == r.problem_id).first()
        if problem:
            revision_items.append(RevisionItemResponse(
                id=r.id,
                problem_id=problem.id,
                problem_title=problem.title,
                problem_topic=problem.topic,
                problem_difficulty=problem.difficulty,
                revision_date=r.revision_date,
                completed=r.completed
            ))

    # Count completed revisions for today
    completed_today = (
        db.query(RevisionSchedule)
        .filter(
            RevisionSchedule.user_id == current_user.id,
            RevisionSchedule.revision_date <= today,
            RevisionSchedule.completed == True
        )
        .count()
    )

    return RevisionTodayResponse(
        total=len(revision_items) + completed_today,
        completed=completed_today,
        revisions=revision_items
    )


@router.post("/{revision_id}/complete", status_code=status.HTTP_200_OK)
def complete_revision(
    revision_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Mark a revision item as completed."""
    revision = db.query(RevisionSchedule).filter(
        RevisionSchedule.id == revision_id,
        RevisionSchedule.user_id == current_user.id
    ).first()

    if not revision:
        raise HTTPException(status_code=404, detail="Revision not found")

    if revision.completed:
        raise HTTPException(status_code=400, detail="Revision already completed")

    revision.completed = True
    db.commit()

    return {"message": "Revision completed!"}
