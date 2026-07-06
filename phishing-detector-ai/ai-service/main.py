from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from model import PhishingModel

app = FastAPI(title="Phishing Detector AI Service", version="1.0.0")

# Enable CORS for local testing and cross-service communication
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Instantiate and train the model on startup
model = PhishingModel()
model.train()

class URLRequest(BaseModel):
    url: str

class EmailRequest(BaseModel):
    text: str

@app.get("/health")
def health():
    return {"status": "healthy", "model_trained": model.is_trained}

@app.post("/analyze/url")
def analyze_url(request: URLRequest):
    if not request.url:
        raise HTTPException(status_code=400, detail="URL cannot be empty")
    try:
        result = model.analyze_url(request.url)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/analyze/email")
def analyze_email(request: EmailRequest):
    if not request.text:
        raise HTTPException(status_code=400, detail="Email text cannot be empty")
    try:
        result = model.analyze_email(request.text)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
