import { getDTI, getRisk } from "./functions"

function BigFile({ object }) {

    const dti = getDTI(object);

    return (
        <div id="big_file">
            <div id="split_area">
                <div id="main_info_panel">
                    <h2>Casefile Information</h2>
                    <p><b>CASE ID</b>: {object.id}</p>
                    <p><b>Name on File</b>: {object.name}</p>
                    <p><b>Date Filed</b>: {object.date_filed}</p>
                    <p><b>Loan Amount</b>: &euro;{object.loan_amount.toLocaleString()}</p>
                    <p><b>Loan Term</b>: {object.mortgage_term} years</p>
                </div>
                <div id="house_info_panel">
                    <h2>Property Information</h2>
                    <p><b>Property Name</b>: {object.property.property_name}</p>
                    <p><b>County</b>: {object.property.county}</p>
                    <p><b>Bedrooms</b>: {object.property.bedroom_count}</p>
                    <p><b>Bathrooms</b>: {object.property.bathroom_count}</p>
                    <p><b>Square Footage</b>: {object.property.square_footage} m<sup>2</sup></p>
                    <p><b>Type</b>: {object.property.property_type}</p>
                    <p><b>BER Rating</b>: {object.property.ber_rating}</p>
                    <p><b>Asking Price</b>: &euro;{object.property.asking_price.toLocaleString()}</p>
                </div>
                <div id="dti_risk_panel">
                    <table id="breakdown_table">
                        <tbody>
                            <tr key="header">
                                <th>Debts</th>
                                <th>Incomes</th>
                            </tr>
                            <tr key="values">
                                <td>&euro;{object.debt.toLocaleString()}</td>
                                <td>&euro;{object.income.toLocaleString()}</td>
                            </tr>
                            <tr key="footer">
                                <td colSpan="2" id="table_dti">DTI: {dti}%</td>
                            </tr>
                        </tbody>
                    </table>
                    <small>Additional Living Expenses: &euro;{object.living_expenses.toLocaleString()}</small><br></br>
                    <small>Risk Level: {getRisk(dti)}</small>
                </div>
                <div className="clears"></div>
            </div>
        </div>
    );
}

export default BigFile;