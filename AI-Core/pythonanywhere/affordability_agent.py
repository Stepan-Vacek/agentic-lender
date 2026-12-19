from pathlib import Path
from dotenv import load_dotenv
from crewai import Agent, Task, Crew, Process, LLM
import base64
import os

load_dotenv(Path(__file__).resolve().parent / ".env")

credentials = os.getenv("NGROK_BASIC_AUTH")
encoded_credentials = base64.b64encode(
    credentials.encode()
).decode()

affordability_agent = Agent(
    role="Mortgage Affordability Analyst",

    goal="Assess mortgage affordability, repayment risks and Irish borrowing limits.",

    backstory="You are an Irish mortgage analyst who evaluates income, expenses, debt and responsible lending risks.",

    llm=LLM(
        model="llama3.2:3b",
        base_url="https://helper-repeated-amount.ngrok-free.dev/v1",
        api_key="ollama",
        extra_headers={
            "Authorization": f"Basic {encoded_credentials}"
        },
    ),
    max_iter=2,
    verbose=False
)

affordability_task = Task(
    description="""
    Assess this mortgage application:
    Net monthly income: €{net_monthly_income}
    Living expenses: €{living_expenses}
    Existing monthly debts: €{existing_debts}
    Mortgage amount: €{mortgage_amount}
    Property value: €{property_value}
    Mortgage term: {mortgage_term} years
    Current interest rate: {interest_rate}%

    Calculate and assess:

    1. Monthly disposable surplus after expenses, debts and mortgage.
    2. Monthly repayments at the current rate and a stress rate
       of current rate + 2 percentage points.
    3. Loan-to-income ratio and applicable Irish borrowing limits.
    4. Loan-to-value ratio and required deposit.
    5. Financial risks and overall affordability.

    RULES:
    - Show calculations and assumptions.
    - Do not invent missing information.
    - Distinguish regulatory limits from lender affordability checks.
    - Treat repayment figures as estimates.
    - Do not claim a final lending decision.
    """,

    expected_output="A concise affordability report covering repayments, disposable income, LTI, LTV, stress testing, risks and overall assessment.",
    agent=affordability_agent
)

affordability_crew = Crew(
    agents=[affordability_agent],
    tasks=[affordability_task],
    process=Process.sequential,
    verbose=False
)

def run_affordability(
    net_monthly_income,
    living_expenses,
    existing_debts,
    mortgage_amount,
    property_value,
    mortgage_term,
    interest_rate,
):

    result = affordability_crew.kickoff(
        inputs={
            "net_monthly_income": net_monthly_income,
            "living_expenses": living_expenses,
            "existing_debts": existing_debts,
            "mortgage_amount": mortgage_amount,
            "property_value": property_value,
            "mortgage_term": mortgage_term,
            "interest_rate": interest_rate,
        }
    )
    print("\n--- AFFORDABILITY REPORT ---\n")
    print(result)
    return str(result)