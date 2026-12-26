import pandas as pd
import joblib
import numpy as np

from sklearn.pipeline import Pipeline
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.svm import LinearSVC
from sklearn.calibration import CalibratedClassifierCV
from sklearn.model_selection import StratifiedKFold, cross_val_predict
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix
from sklearn.metrics.pairwise import cosine_similarity


# ==========================================
# 1. LOAD DATASET
# ==========================================

df = pd.read_csv("intent_dataset.csv")

print("=" * 50)
print("SYNORA INTENT CLASSIFICATION TRAINING")
print("=" * 50)

print("\nOriginal Dataset:", len(df))


# ==========================================
# 2. CLEAN DATASET
# ==========================================

df = df.dropna(subset=["question", "intent"])

df["question"] = df["question"].astype(str).str.strip()
df["intent"] = df["intent"].astype(str).str.strip()

df = df[
    (df["question"] != "") &
    (df["intent"] != "")
]

df = df[
    ~(
        (df["question"].str.lower() == "question") &
        (df["intent"].str.lower() == "intent")
    )
]

df = df.drop_duplicates(
    subset=["question"]
).reset_index(drop=True)

print("Clean Dataset:", len(df))
print("Total Intents:", df["intent"].nunique())


# ==========================================
# 3. INTENT DISTRIBUTION
# ==========================================

counts = df["intent"].value_counts()

print("\nIntent Distribution:")
print(counts)

print("\nMinimum Examples:", counts.min())
print("Maximum Examples:", counts.max())

if counts.min() < 5:
    raise ValueError("Each intent needs at least 5 examples.")

X = df["question"]
y = df["intent"]


# ==========================================
# 4. BASE MODEL
# ==========================================

base_model = Pipeline([
    ("tfidf", TfidfVectorizer(
        lowercase=True,
        strip_accents="unicode",
        ngram_range=(1, 2),
        sublinear_tf=True,
        min_df=1,
        max_df=0.98
    )),

    ("classifier", LinearSVC(
        C=1.0,
        class_weight="balanced",
        random_state=42,
        max_iter=10000
    ))
])


# ==========================================
# 5. CROSS VALIDATION
# ==========================================

cv = StratifiedKFold(
    n_splits=5,
    shuffle=True,
    random_state=42
)

print("\nStarting 5-Fold Cross Validation...")

predictions = cross_val_predict(
    base_model,
    X,
    y,
    cv=cv
)

accuracy = accuracy_score(y, predictions)

print("\n5-Fold CV Accuracy:",
      round(accuracy * 100, 2), "%")

print("\nClassification Report:")

print(classification_report(
    y,
    predictions,
    zero_division=0
))

labels = sorted(y.unique())

print("\nConfusion Matrix:")
print(confusion_matrix(
    y,
    predictions,
    labels=labels
))


# ==========================================
# 6. TRAIN TF-IDF
# ==========================================

print("\nTraining TF-IDF Vectorizer...")

vectorizer = TfidfVectorizer(
    lowercase=True,
    strip_accents="unicode",
    ngram_range=(1, 2),
    sublinear_tf=True,
    min_df=1,
    max_df=0.98
)

X_vectorized = vectorizer.fit_transform(X)


# ==========================================
# 7. CALIBRATED CLASSIFIER
# ==========================================

print("\nTraining Calibrated SVM...")

classifier = CalibratedClassifierCV(
    estimator=LinearSVC(
        C=1.0,
        class_weight="balanced",
        random_state=42,
        max_iter=10000
    ),
    method="sigmoid",
    cv=3
)

classifier.fit(X_vectorized, y)


# ==========================================
# 8. SAVE MODEL AND TRAINING VECTORS
# ==========================================

train_vectors = X_vectorized

model_data = {
    "vectorizer": vectorizer,
    "classifier": classifier,
    "train_vectors": train_vectors,
    "intents": sorted(y.unique())
}

joblib.dump(
    model_data,
    "synora_model.joblib"
)

print("\n" + "=" * 50)
print("SYNORA TRAINING COMPLETED!")
print("=" * 50)

print("Model Saved: synora_model.joblib")
print("Training Samples:", len(X))
print("Total Intents:", y.nunique())
print("Probability Calibration: Enabled")
print("Similarity Detection: Enabled")