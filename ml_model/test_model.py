import joblib
import numpy as np
from sklearn.metrics.pairwise import cosine_similarity

# Load saved model
data = joblib.load("synora_model.joblib")

vectorizer = data["vectorizer"]
classifier = data["classifier"]
train_vectors = data["train_vectors"]

# Initial thresholds - tune after testing
CONFIDENCE_THRESHOLD = 0.35
SIMILARITY_THRESHOLD = 0.20

print("=" * 45)
print("       SYNORA INTENT TESTING SYSTEM")
print("=" * 45)

print("Type 'exit' to stop.\n")

while True:

    question = input("You: ").strip()

    if question.lower() == "exit":
        print("Testing finished!")
        break

    if not question:
        print("Please enter a question.")
        continue

    # Convert question into TF-IDF
    question_vector = vectorizer.transform([question])

    # Predict intent
    probabilities = classifier.predict_proba(question_vector)[0]

    best_index = np.argmax(probabilities)

    predicted_intent = classifier.classes_[best_index]
    confidence = probabilities[best_index]

    # Find similarity with training questions
    similarities = cosine_similarity(
        question_vector,
        train_vectors
    )

    similarity = float(np.max(similarities))

    print("\nPredicted Intent:", predicted_intent)
    print("Calibrated Confidence: {:.2f}%".format(
        confidence * 100
    ))
    print("Question Similarity: {:.2f}%".format(
        similarity * 100
    ))

    # Unknown detection
    if (
        confidence < CONFIDENCE_THRESHOLD
        or similarity < SIMILARITY_THRESHOLD
    ):
        print("Final Status: UNKNOWN / OUT OF SCOPE")
    else:
        print("Final Status: ACCEPTED")

    print("-" * 45)