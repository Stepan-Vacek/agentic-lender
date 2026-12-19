from affordability_agent import run_affordability
from valuation_agent import run_valuation
from researcher_agent import run_researcher
from strategist_agent import run_strategist

def run_all_agents(application_data):
    print("\n========== STARTING MORTGAGE ASSESSMENT ==========\n")
    # 1. Research current mortgage interest rates
    print("\nRunning Researcher Agent...")
    research_results = run_researcher()

    interest_rate = research_results["interest_rate"]
    researcher_report = research_results["research_report"]

    # 2. Run Valuation Agent
    print("\nRunning Valuation Agent...")
    valuation_results = run_valuation(
        asking_price=application_data["asking_price"],
        bedrooms=application_data["bedrooms"],
        bathrooms=application_data["bathrooms"],
        floor_area=application_data["floor_area"],
        property_type=application_data["property_type"],
        county=application_data["county"],
        ber_rating=application_data["ber_rating"],
        loan_amount=application_data["mortgage_amount"]
    )

    valuation_report = valuation_results["valuation_report"]
    model_valuation = valuation_results["model_valuation"]

    # 3. Run Affordability Agent
    print("\nRunning Affordability Agent...")
    affordability_report = run_affordability(
        net_monthly_income=application_data["net_monthly_income"],
        living_expenses=application_data["living_expenses"],
        existing_debts=application_data["existing_debts"],
        mortgage_amount=application_data["mortgage_amount"],
        property_value=model_valuation,
        mortgage_term=application_data["mortgage_term"],
        interest_rate=interest_rate
    )

    # 4. Run Strategist Agent
    print("\nRunning Strategist Agent...")
    final_report = run_strategist(
        affordability_report=affordability_report,
        valuation_report=valuation_report,
        researcher_report=researcher_report
    )

    print("\n========== FINAL CREDIT MEMORANDUM ==========\n")
    print(final_report)
    return final_report



if __name__ == "__main__":

    test_data = {
        "net_monthly_income": 4800,
        "living_expenses": 1800,
        "existing_debts": 200,
        "mortgage_amount": 280000,
        "mortgage_term": 30,
        "asking_price": 350000,
        "bedrooms": 3,
        "bathrooms": 2,
        "floor_area": 110,
        "property_type": "Semi-D",
        "county": "Dublin",
        "ber_rating": "B2"
    }

    run_all_agents(test_data)
