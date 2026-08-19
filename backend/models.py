from sqlalchemy import Column, Integer, String, Boolean, Text, DateTime, Date, ForeignKey
from sqlalchemy.orm import relationship
from datetime import datetime

from database import Base


class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(100), nullable=False)
    email = Column(String(255), unique=True, index=True, nullable=False)
    hashed_password = Column(String(255), nullable=False)
    created_at = Column(DateTime, default=datetime.utcnow)

    # Relationships
    user_problems = relationship("UserProblem", back_populates="user", cascade="all, delete-orphan")
    revision_schedules = relationship("RevisionSchedule", back_populates="user", cascade="all, delete-orphan")


class Problem(Base):
    __tablename__ = "problems"

    id = Column(Integer, primary_key=True, index=True)
    title = Column(String(200), nullable=False)
    difficulty = Column(String(10), nullable=False)  # Easy, Medium, Hard
    topic = Column(String(50), nullable=False, index=True)
    description = Column(Text, nullable=False)
    link = Column(String(500), nullable=True)  # Optional external link (e.g., LeetCode)

    # Relationships
    user_problems = relationship("UserProblem", back_populates="problem", cascade="all, delete-orphan")
    revision_schedules = relationship("RevisionSchedule", back_populates="problem", cascade="all, delete-orphan")


class UserProblem(Base):
    __tablename__ = "user_problems"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    problem_id = Column(Integer, ForeignKey("problems.id"), nullable=False)
    solved = Column(Boolean, default=False)
    bookmarked = Column(Boolean, default=False)
    notes = Column(Text, default="")
    last_attempted = Column(DateTime, nullable=True)
    solved_at = Column(DateTime, nullable=True)

    # Relationships
    user = relationship("User", back_populates="user_problems")
    problem = relationship("Problem", back_populates="user_problems")


class RevisionSchedule(Base):
    __tablename__ = "revision_schedules"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    problem_id = Column(Integer, ForeignKey("problems.id"), nullable=False)
    revision_date = Column(Date, nullable=False, index=True)
    completed = Column(Boolean, default=False)
    created_at = Column(DateTime, default=datetime.utcnow)

    # Relationships
    user = relationship("User", back_populates="revision_schedules")
    problem = relationship("Problem", back_populates="revision_schedules")
