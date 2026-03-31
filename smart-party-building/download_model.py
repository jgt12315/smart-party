
import os
import sys
from huggingface_hub import snapshot_download

# Use HF Mirror
os.environ["HF_ENDPOINT"] = "https://hf-mirror.com"

model_id = "shibing624/AIGC_text_detector"
local_dir = os.path.abspath("./ai_detection/model_cache/models--shibing624--AIGC_text_detector")

print(f"Start downloading {model_id} to {local_dir} using mirror https://hf-mirror.com ...")

try:
    snapshot_download(
        repo_id=model_id, 
        local_dir=local_dir, 
        # local_dir_use_symlinks=False, # Deprecated
        # resume_download=True # Deprecated
    )
    print("Download complete successfully.")
    
    # Check if dir exists and list content
    if os.path.exists(local_dir):
        print(f"Directory {local_dir} exists.")
        print(f"Content: {os.listdir(local_dir)}")
    else:
        print(f"Directory {local_dir} DOES NOT exist!")
        
except Exception as e:
    print(f"Download failed: {e}")
    import traceback
    traceback.print_exc()
    sys.exit(1)
