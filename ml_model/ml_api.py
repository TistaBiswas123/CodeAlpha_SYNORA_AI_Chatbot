import json
import joblib
import numpy as np

from pathlib import Path
from http.server import BaseHTTPRequestHandler, HTTPServer
from sklearn.metrics.pairwise import cosine_similarity

# =====================================
# LOAD TRAINED SYNORA MODEL
# =====================================

MODEL_PATH = Path(__file__).with_name("synora_model.joblib")

data = joblib.load(MODEL_PATH)

vectorizer = data["vectorizer"]
classifier = data["classifier"]
train_vectors = data["train_vectors"]

CONFIDENCE_THRESHOLD = 0.35
SIMILARITY_THRESHOLD = 0.20

print("SYNORA ML MODEL LOADED")
print("Total intents:", len(data["intents"]))


# =====================================
# PREDICTION FUNCTION
# =====================================

def predict_intent(question):

    question = question.strip()

    if not question:
        return {
            "accepted": False,
            "intent": "unknown",
            "confidence": 0.0,
            "similarity": 0.0
        }

    question_vector = vectorizer.transform([question])

    probabilities = classifier.predict_proba(question_vector)[0]

    best_index = int(np.argmax(probabilities))

    predicted_intent = str(classifier.classes_[best_index])
    confidence = float(probabilities[best_index])

    similarities = cosine_similarity(
        question_vector,
        train_vectors
    )

    similarity = float(np.max(similarities))

    accepted = (
        confidence >= CONFIDENCE_THRESHOLD
        and similarity >= SIMILARITY_THRESHOLD
    )

    return {
        "accepted": bool(accepted),
        "intent": predicted_intent if accepted else "unknown",
        "predicted_intent": predicted_intent,
        "confidence": round(confidence, 4),
        "similarity": round(similarity, 4)
    }


# =====================================
# HTTP API
# =====================================

class SynoraHandler(BaseHTTPRequestHandler):

    def send_json(self, status, result):

        body = json.dumps(result).encode("utf-8")

        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()

        self.wfile.write(body)

    def do_GET(self):

        if self.path == "/health":
            self.send_json(200, {
                "status": "online",
                "service": "SYNORA ML API",
                "intents": len(data["intents"])
            })
        else:
            self.send_json(404, {"error": "Endpoint not found"})

    def do_POST(self):

        if self.path != "/predict":
            self.send_json(404, {"error": "Endpoint not found"})
            return

        try:
            length = int(self.headers.get("Content-Length", 0))

            if length <= 0 or length > 10000:
                self.send_json(400, {"error": "Invalid request size"})
                return

            raw = self.rfile.read(length)
            payload = json.loads(raw.decode("utf-8"))

            question = payload.get("question", "")

            if not isinstance(question, str):
                self.send_json(400, {"error": "Question must be text"})
                return

            result = predict_intent(question)

            self.send_json(200, result)

        except (json.JSONDecodeError, UnicodeDecodeError):
            self.send_json(400, {"error": "Invalid JSON"})
        except Exception as e:
            print("Prediction error:", e)
            self.send_json(500, {"error": "Prediction failed"})

    def log_message(self, format, *args):
        print("[SYNORA API]", format % args)


# =====================================
# START SERVER
# =====================================

if __name__ == "__main__":

    server = HTTPServer(
        ("127.0.0.1", 5000),
        SynoraHandler
    )

    print("\nSYNORA ML API running!")
    print("Address: http://127.0.0.1:5000")
    print("Health:  http://127.0.0.1:5000/health")
    print("Press CTRL+C to stop.\n")

    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nSYNORA ML API stopped.")
        server.server_close()