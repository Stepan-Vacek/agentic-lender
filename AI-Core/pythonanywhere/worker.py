import json
import time
from pathlib import Path

from run_all import run_all_agents

BASE_DIR = Path(__file__).resolve().parent
JOBS_DIR = BASE_DIR / "jobs"

JOBS_DIR.mkdir(exist_ok=True)


def save_job(path, job):
    temp_path = path.with_suffix(".tmp")

    with open(temp_path, "w") as file:
        json.dump(job, file, default=str)

    temp_path.replace(path)


def process_jobs():
    for job_path in sorted(JOBS_DIR.glob("*.json")):

        try:
            with open(job_path, "r") as file:
                job = json.load(file)

            if job.get("status") != "queued":
                continue

            print(f"Starting job: {job_path.stem}", flush=True)

            job["status"] = "running"
            save_job(job_path, job)

            try:
                result = run_all_agents(job["input"])

                job["status"] = "completed"
                job["report"] = result

                print(f"Completed job: {job_path.stem}", flush=True)

            except Exception as error:
                job["status"] = "failed"
                job["error"] = str(error)

                print(f"Job failed: {error}", flush=True)

            save_job(job_path, job)

        except Exception as error:
            print(f"Worker error: {error}", flush=True)


if __name__ == "__main__":
    print("Mortgage assessment worker started.", flush=True)

    while True:
        process_jobs()
        time.sleep(2)
