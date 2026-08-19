from pydantic import BaseModel, EmailStr
from typing import Optional, List
from datetime import datetime, date


# ─── Auth Schemas ─────────────────────────────────────────

class UserCreate(BaseModel):
    name: str
    email: EmailStr
    password: str


class UserLogin(BaseModel):
    email: EmailStr
    password: str


class UserResponse(BaseModel):
    id: int
    name: str
    email: str
    created_at: datetime

    class Config:
        from_attributes = True


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: UserResponse


# ─── Problem Schemas ──────────────────────────────────────

class ProblemResponse(BaseModel):
    id: int
    title: str
    difficulty: str
    topic: str
    description: str
    link: Optional[str] = None

    class Config:
        from_attributes = True


class UserProblemStatus(BaseModel):
    solved: bool = False
    bookmarked: bool = False
    notes: str = ""
    last_attempted: Optional[datetime] = None
    solved_at: Optional[datetime] = None


class ProblemDetailResponse(BaseModel):
    id: int
    title: str
    difficulty: str
    topic: str
    description: str
    link: Optional[str] = None
    user_status: Optional[UserProblemStatus] = None
    revision_schedule: List["RevisionItemResponse"] = []

    class Config:
        from_attributes = True


class ProblemListResponse(BaseModel):
    id: int
    title: str
    difficulty: str
    topic: str
    solved: bool = False
    bookmarked: bool = False

    class Config:
        from_attributes = True


class NotesUpdate(BaseModel):
    notes: str


# ─── Revision Schemas ────────────────────────────────────

class RevisionItemResponse(BaseModel):
    id: int
    problem_id: int
    problem_title: str
    problem_topic: str
    problem_difficulty: str
    revision_date: date
    completed: bool

    class Config:
        from_attributes = True


class RevisionTodayResponse(BaseModel):
    total: int
    completed: int
    revisions: List[RevisionItemResponse]


# ─── Analytics Schemas ────────────────────────────────────

class AnalyticsOverview(BaseModel):
    solved: int
    attempted: int
    streak: int
    total_problems: int
    revision_due: int


class TopicStat(BaseModel):
    topic: str
    solved: int
    total: int


class DifficultyStat(BaseModel):
    solved: int
    total: int


class DifficultyStats(BaseModel):
    easy: DifficultyStat
    medium: DifficultyStat
    hard: DifficultyStat


class DailyActivity(BaseModel):
    date: date
    count: int


class WeeklyActivityResponse(BaseModel):
    activities: List[DailyActivity]
