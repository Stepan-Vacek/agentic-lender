from pathlib import Path
from dotenv import load_dotenv
from crewai import Agent, Task, Crew, Process

load_dotenv(Path(__file__).resolve().parent / ".env")

strategist_agent = Agent(
    role="Mortgage Credit Strategist",
    goal="Review mortgage assessments and recommend whether to approve, conditionally approve or decline.",
    backstory="You are an Irish mortgage credit specialist who evaluates affordability, property risks and market conditions.",
    llm="groq/qwen/qwen3.8-27b",
    max_iter=2,
    verbose=False
)

strategist_task = Task(
    description="""
    Review these three mortgage assessment reports:

    AFFORDABILITY:
    {affordability_report}

    VALUATION:
    {valuation_report}

    MARKET RESEARCH:
    {researcher_report}

    Assess affordability, repayment risks, property valuation,
    LTV and market conditions.

    Identify conflicting information, missing data and risks.

    Select ONE recommendation:
    APPROVE, CONDITIONALLY APPROVE or DECLINE.

    Produce a concise credit memorandum containing:

    1. Application Summary
    2. Affordability Assessment
    3. Property Valuation and LTV
    4. Market Considerations
    5. Identified Risks
    6. Outstanding Conditions
    7. Final Recommendation and Justification

    RULES:
    - Use evidence from the supplied reports.
    - Do not invent figures or missing information.
    - Treat model valuations as estimates.
    - Do not claim regulatory compliance without evidence.
    - The recommendation is not a binding lending decision.
    """,
    expected_output="A concise credit memorandum with one final lending recommendation.",
    agent=strategist_agent
)

strategist_crew = Crew(
    agents=[strategist_agent],
    tasks=[strategist_task],
    process=Process.sequential,
    verbose=False
)

def run_strategist(affordability_report, valuation_report, researcher_report):
    result = strategist_crew.kickoff(
        inputs={
            "affordability_report": affordability_report,
            "valuation_report": valuation_report,
            "researcher_report": researcher_report
        }
    )
    print("\n--- CREDIT MEMORANDUM ---\n")
    print(result)
    return str(result)