from pathlib import Path
from dotenv import load_dotenv
from crewai import Agent, Task, Crew, Process, LLM
from crewai_tools import SerperDevTool
from pydantic import BaseModel, Field

load_dotenv(Path(__file__).resolve().parent / ".env")

class ResearchOutput(BaseModel):
    interest_rate: float = Field(description="Annual mortgage interest rate as a percentage")
    rate_description: str = Field(description="What type of mortgage rate this represents")
    source_url: str = Field(description="URL supporting the interest rate")
    publication_date: str = Field(description="Date of the source")
    research_report: str = Field(description="Summary of Irish mortgage market research")

search_tool = SerperDevTool(n_results=3)

researcher_agent = Agent(
    role="Mortgage Researcher",
    goal="Research current Irish mortgage rates and market conditions.",
    backstory="You research Irish mortgage rates using reliable sources.",
    tools=[search_tool],
    llm=LLM("groq/qwen/qwen3.8-27b", max_tokens=800),
    max_iter=2,
    verbose=False
)

research_task = Task(
    description="""
    Research the Irish mortgage market.

    Find the latest average interest rate for new Irish mortgages.
    Prefer official Central Bank of Ireland or ECB sources.

    Also briefly cover:
    - ECB policy rates
    - Irish mortgage market trends
    - Relevant Central Bank updates

    Include source URLs and publication dates.

    Return the mortgage interest rate as a numerical percentage.
    Do not confuse ECB policy rates with mortgage rates.
    Do not invent figures or sources.
    """,
    expected_output="A numerical mortgage rate and a short sourced market report.",
    output_pydantic=ResearchOutput,
    agent=researcher_agent
)

research_crew = Crew(
    agents=[researcher_agent],
    tasks=[research_task],
    process=Process.sequential,
    verbose=False
)

def run_researcher():
    result = research_crew.kickoff()
    research = result.pydantic
    if research is None:
        raise ValueError("Researcher did not return structured results.")
    print("\n--- RESEARCH REPORT ---\n")
    print(research.research_report)
    print("\nInterest Rate:", research.interest_rate, "%")
    print("Rate Source:", research.source_url)
    return {
        "interest_rate": research.interest_rate,
        "research_report": research.research_report
    }

if __name__ == "__main__":
    run_researcher()