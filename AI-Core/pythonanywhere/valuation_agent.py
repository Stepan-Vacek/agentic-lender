import os
from pathlib import Path
from dotenv import load_dotenv
from crewai import Agent, Task, Crew, Process, LLM
import joblib
import pandas as pd

load_dotenv(Path(__file__).resolve().parent / ".env")


print("Loading regression model...")

project_path = Path(__file__).resolve().parents[3]
model_path = Path(__file__).resolve().parent / "Gradient Boosting Model.joblib"

model = joblib.load(model_path)

print("Regression model loaded!")

valuation_agent = Agent(
    role="Property Valuation Analyst",
    goal="Assess property values and collateral risk.",
    backstory="You analyse Irish property valuations and mortgage LTV.",
    llm = LLM(
    model="openrouter/openrouter/free",
    base_url="https://openrouter.ai/api/v1",
    api_key=os.getenv("OPENROUTER_API_KEY")
    ),
    max_iter=2,
    verbose=False
)

valuation_task = Task(
    description="""
    Assess this property:

    Asking price: €{asking_price}
    Model valuation: €{model_valuation}
    Loan amount: €{loan_amount}

    Calculate the percentage difference:
    ((asking price - valuation) / valuation) * 100.

    Calculate LTV:
    (loan / valuation) * 100.

    Identify overvaluation and collateral risk.
    Give a clear conclusion.

    Treat model values as estimates.
    Do not invent information.
    """,
    expected_output="A short report showing calculations, risks and conclusion.",
    agent=valuation_agent
)

valuation_crew = Crew(
    agents=[valuation_agent],
    tasks=[valuation_task],
    process=Process.sequential,
    verbose=True
)

def run_valuation(
    asking_price,
    bedrooms,
    bathrooms,
    floor_area,
    property_type,
    county,
    ber_rating,
    loan_amount
):
    print("\nStarting valuation process...")
    property_data = pd.DataFrame([{
        "Number of Bedrooms": bedrooms,
        "Number of Bathrooms": bathrooms,
        "Floor Area (m2)": floor_area,
        "Property Type": property_type,
        "County": county,
        "BER Rating": ber_rating
    }])
    model_valuation = model.predict(property_data)[0]
    print(f"\nPredicted property valuation: €{model_valuation:,.2f}")
    result = valuation_crew.kickoff(
        inputs={
            "asking_price": asking_price,
            "model_valuation": round(float(model_valuation), 2),
            "loan_amount": loan_amount
        }
    )
    print("\n--- PROPERTY VALUATION REPORT ---\n")
    print(result)
    return {
        "model_valuation": float(model_valuation),
        "valuation_report": str(result)
    }
