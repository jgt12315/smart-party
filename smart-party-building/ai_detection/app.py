from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from model import detector
import logging

app = FastAPI(title="AI Text Detector")
logger = logging.getLogger("api")

class DetectRequest(BaseModel):
    text: str

class DetectResponse(BaseModel):
    ai_probability: float
    label: str

@app.post("/detect", response_model=DetectResponse)
async def detect(request: DetectRequest):
    try:
        # Log request details for debugging
        text_preview = request.text[:50].replace('\n', ' ') + "..." if len(request.text) > 50 else request.text
        logger.info(f"Received detection request. Length: {len(request.text)}, Preview: {text_preview}")
        
        result = detector.predict(request.text)
        if result["label"] == "Error":
             # We degrade gracefully as requested, returning 0.0 instead of 500
             logger.error("Prediction failed or model not loaded.")
             return DetectResponse(ai_probability=0.0, label="Error")
             
        logger.info(f"Prediction result: {result}")
        return DetectResponse(ai_probability=result["ai_probability"], label=result["label"])
    except Exception as e:
        logger.error(f"API Error: {e}")
        return DetectResponse(ai_probability=0.0, label="Error")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
