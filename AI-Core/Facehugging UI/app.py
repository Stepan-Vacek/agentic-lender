import gradio as gr
import joblib
import spaces
import pandas as pd

# Load da model
model = joblib.load("Gradient Boosting Model.joblib")

@spaces.GPU(duration=1)
def predict_price(
    bedrooms,
    bathrooms,
    floor_area,
    property_type,
    county,
    ber_rating
):

    # Data the Frame
    input_data = pd.DataFrame([{
        "Number of Bedrooms": bedrooms,
        "Number of Bathrooms": bathrooms,
        "Floor Area (m2)": floor_area,
        "Property Type": property_type,
        "County": county,
        "BER Rating": ber_rating
    }])

    prediction = model.predict(input_data)[0]
    return f"€{prediction:,.2f}"


# I'M INTERFACING IT
with gr.Blocks(title="Irish Property Valuation") as demo:
    gr.Markdown("# Irish Property Valuation")
    gr.Markdown(
        "Enter the details below to estimate a property's value."
    )
    with gr.Row():
        bedrooms = gr.Number(
            label="Number of Bedrooms",
            minimum=0,
            precision=0
        )
        bathrooms = gr.Number(
            label="Number of Bathrooms",
            minimum=0,
            precision=0
        )

    with gr.Row():
        floor_area = gr.Number(
            label="Floor Area (m²)",
            minimum=0
        )
        property_type = gr.Textbox(
            label="Property Type",
            placeholder="e.g. Semi-D"
        )

    with gr.Row():
        county = gr.Textbox(
            label="County",
            placeholder="e.g. Cork"
        )
        ber_rating = gr.Textbox(
            label="BER Rating",
            placeholder="e.g. B2"
        )

    predict_button = gr.Button(
        "Estimate Property Value",
        variant="primary"
    )
    prediction_output = gr.Textbox(
        label="Estimated Property Value",
        interactive=False
    )

    predict_button.click(
        fn=predict_price,
        inputs=[
            bedrooms,
            bathrooms,
            floor_area,
            property_type,
            county,
            ber_rating
        ],
        outputs=prediction_output
    )

demo.launch()
