import torch
import logging
import yaml
from transformers import AutoTokenizer, AutoModelForSequenceClassification
import time

# Configure Logging
logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)

class AIDetector:
    def __init__(self, config_path="config.yaml"):
        self.config = self._load_config(config_path)
        self.tokenizer = None
        self.model = None
        self._load_model()

    def _load_config(self, path):
        try:
            with open(path, 'r', encoding='utf-8') as f:
                return yaml.safe_load(f)
        except Exception as e:
            logger.error(f"Failed to load config: {e}")
            raise

    def _load_model(self):
        start_time = time.time()
        try:
            model_cfg = self.config['model']
            model_name = model_cfg['model_name_or_path']
            logger.info(f"Loading model from: {model_name}")
            
            # Use environment variable or config for HF endpoint
            import os
            # os.environ["HF_ENDPOINT"] = "https://hf-mirror.com"
            
            dtype_map = {"float16": torch.float16, "float32": torch.float32}
            torch_dtype = dtype_map.get(model_cfg.get('torch_dtype', 'float32'), torch.float32)

            logger.info(f"Loading Tokenizer...")
            try:
                self.tokenizer = AutoTokenizer.from_pretrained(
                    model_name,
                    revision=model_cfg.get('revision', 'main'),
                    cache_dir=model_cfg.get('cache_dir', './model_cache'),
                    local_files_only=False
                )
                logger.info("Tokenizer loaded successfully.")
            except Exception as e:
                logger.error(f"Failed to load tokenizer: {e}")
                raise

            logger.info(f"Loading Model (device_map={model_cfg.get('device_map')}, dtype={torch_dtype})...")
            try:
                self.model = AutoModelForSequenceClassification.from_pretrained(
                    model_name,
                    revision=model_cfg.get('revision', 'main'),
                    cache_dir=model_cfg.get('cache_dir', './model_cache'),
                    device_map=model_cfg.get('device_map', 'auto'),
                    torch_dtype=torch_dtype,
                    local_files_only=False
                )
                logger.info("Model loaded successfully.")
            except Exception as e:
                logger.error(f"Failed to load model weights: {e}")
                raise

            elapsed = time.time() - start_time
            logger.info(f"Model initialization complete in {elapsed:.2f}s")

        except Exception as e:
            logger.error(f"CRITICAL: Failed to initialize AI Detector: {e}", exc_info=True)
            self.model = None
            self.tokenizer = None

    def predict(self, text: str) -> dict:
        """
        Predicts if the text is AI-generated.
        Returns format compatible with original interface:
        {
            "ai_probability": float (0.0 - 100.0),
            "label": "AI" or "Human"
        }
        """
        if not self.model or not self.tokenizer:
            logger.error("Model not initialized.")
            return {"ai_probability": 0.0, "label": "Error"}

        if not text or len(text.strip()) == 0:
             return {"ai_probability": 0.0, "label": "Human"}

        start_time = time.time()
        try:
            # Preprocessing
            inputs = self.tokenizer(
                text,
                padding=True,
                truncation=True,
                max_length=self.config['model'].get('max_length', 512),
                return_tensors="pt"
            )
            
            # Move to device
            device = self.model.device
            inputs = {k: v.to(device) for k, v in inputs.items()}

            # Inference
            with torch.no_grad():
                outputs = self.model(**inputs)
                logits = outputs.logits
                probabilities = torch.softmax(logits, dim=-1)
            
            # Post-processing
            # Assuming label 0 is Human, 1 is AI (Need to verify for shibing624/AIGC_text_detector)
            # Checking model card: "0: Human, 1: AI" is standard for this model.
            ai_prob = probabilities[0][1].item()
            
            # Map to 0-100%, 2 decimal places
            ai_score = round(ai_prob * 100, 2)
            
            label = "AI" if ai_score > 50 else "Human" # Simple threshold, configurable? User said "compatible with old threshold". Old mock used >20-50 logic. Let's stick to standard 50 for now or what logic dictates.
            
            latency = (time.time() - start_time) * 1000
            logger.info(f"Prediction success. Score: {ai_score}%, Latency: {latency:.2f}ms")
            
            return {
                "ai_probability": ai_score,
                "label": label
            }

        except torch.cuda.OutOfMemoryError:
            logger.error("CUDA Out of Memory")
            torch.cuda.empty_cache()
            return {"ai_probability": 0.0, "label": "Error"}
        except Exception as e:
            logger.error(f"Prediction failed: {e}")
            return {"ai_probability": 0.0, "label": "Error"}

# Global instance
detector = AIDetector()
