from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from sqlalchemy import func
from datetime import date, timedelta
from typing import List

from database import get_db
from models import User, Problem, UserProblem, RevisionSchedule
from schemas import (
    AnalyticsOverview, TopicStat, DifficultyStats, DifficultyStat,
    DailyActivity, WeeklyActivityResponse
)
from auth import get_current_user

router = APIRouter(prefix="/api/analytics", tags=["Analytics"])


def calculate_streak(db: Session, user_id: int) -> int:
    """
    Calculate current streak: consecutive days (backwards from today)
    where the user either solved a problem or completed a revision.
    """
    today = date.today()
    streak = 0

    for i in range(365):  # Check up to a year back
        check_date = today - timedelta(days=i)

        # Check if user solved any problem on this date
        solved_on_date = db.query(UserProblem).filter(
            UserProblem.user_id == user_id,
            func.date(UserProblem.solved_at) == check_date
        ).first()

        # Check if user completed any revision on this date
        revised_on_date = db.query(RevisionSchedule).filter(
            RevisionSchedule.user_id == user_id,
            RevisionSchedule.revision_date == check_date,
            RevisionSchedule.completed == True
        ).first()

        if solved_on_date or revised_on_date:
            streak += 1
        else:
            # Allow skipping today if no activity yet (streak continues from yesterday)
            if i == 0:
                continue
            break

    return streak


@router.get("/overview", response_model=AnalyticsOverview)
def get_overview(
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Get overall analytics: solved, attempted, streak, total problems, revisions due."""
    total_problems = db.query(Problem).count()

    solved = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.solved == True
    ).count()

    attempted = db.query(UserProblem).filter(
        UserProblem.user_id == current_user.id,
        UserProblem.last_attempted.isnot(None)
    ).count()

    revision_due = db.query(RevisionSchedule).filter(
        RevisionSchedule.user_id == current_user.id,
        RevisionSchedule.revision_date <= date.today(),
        RevisionSchedule.completed == False
    ).count()

    streak = calculate_streak(db, current_user.id)

    return AnalyticsOverview(
        solved=solved,
        attempted=attempted,
        streak=streak,
        total_problems=total_problems,
        revision_due=revision_due
    )


@router.get("/by-topic", response_model=List[TopicStat])
def get_by_topic(
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Get problems solved per topic."""
    # Get all unique topics
    topics = db.query(Problem.topic).distinct().all()
    result = []

    for (topic,) in topics:
        total = db.query(Problem).filter(Problem.topic == topic).count()
        solved = (
            db.query(UserProblem)
            .join(Problem)
            .filter(
                UserProblem.user_id == current_user.id,
                UserProblem.solved == True,
                Problem.topic == topic
            )
            .count()
        )
        result.append(TopicStat(topic=topic, solved=solved, total=total))

    return result


@router.get("/by-difficulty", response_model=DifficultyStats)
def get_by_difficulty(
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Get solved/total for each difficulty level."""
    stats = {}
    for difficulty in ["Easy", "Medium", "Hard"]:
        total = db.query(Problem).filter(Problem.difficulty == difficulty).count()
        solved = (
            db.query(UserProblem)
            .join(Problem)
            .filter(
                UserProblem.user_id == current_user.id,
                UserProblem.solved == True,
                Problem.difficulty == difficulty
            )
            .count()
        )
        stats[difficulty.lower()] = DifficultyStat(solved=solved, total=total)

    return DifficultyStats(**stats)


@router.get("/weekly", response_model=WeeklyActivityResponse)
def get_weekly_activity(
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    """Get daily activity for the last 7 days."""
    today = date.today()
    activities = []

    for i in range(6, -1, -1):  # 6 days ago to today
        check_date = today - timedelta(days=i)

        # Count problems solved on this date
        solved_count = db.query(UserProblem).filter(
            UserProblem.user_id == current_user.id,
            func.date(UserProblem.solved_at) == check_date
        ).count()

        # Count revisions completed on this date
        revision_count = db.query(RevisionSchedule).filter(
            RevisionSchedule.user_id == current_user.id,
            RevisionSchedule.revision_date == check_date,
            RevisionSchedule.completed == True
        ).count()

        activities.append(DailyActivity(
            date=check_date,
            count=solved_count + revision_count
        ))

    return WeeklyActivityResponse(activities=activities)
