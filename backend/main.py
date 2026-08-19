from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from database import engine, Base
from routers import auth_router, problems_router, revision_router, analytics_router

# Create database tables
Base.metadata.create_all(bind=engine)

# ─── App ──────────────────────────────────────────────────

app = FastAPI(
    title="CodeTrack API",
    description="Backend API for CodeTrack — DSA problem tracker with smart revision scheduling",
    version="1.0.0"
)

# ─── CORS ─────────────────────────────────────────────────

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # In production, restrict to your domain
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ─── Routers ──────────────────────────────────────────────

app.include_router(auth_router.router)
app.include_router(problems_router.router)
app.include_router(revision_router.router)
app.include_router(analytics_router.router)


# ─── Root ─────────────────────────────────────────────────

@app.get("/")
def root():
    return {
        "app": "CodeTrack API",
        "version": "1.0.0",
        "docs": "/docs",
        "status": "running"
    }


@app.get("/health")
def health_check():
    return {"status": "healthy"}
