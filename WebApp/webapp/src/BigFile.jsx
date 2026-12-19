import { getDTI, getRisk } from "./functions"

function BigFile({ object }) {

    const debt_length = object.debts.length
    const income_length = object.incomes.length
    const bigger = (debt_length > income_length) ? debt_length : income_length

    const debts = object.debts.map(item => {
        if (item.debt_value % 1 != 0) {
            return (<td key={item.debt_name}> {item.debt_name}: &euro;{item.debt_value.toFixed(2).toLocaleString()}</td>)
        }
        else {
            return (<td key={item.debt_name}> {item.debt_name}: &euro;{item.debt_value.toLocaleString()}</td>)
        }
    })

    const incomes = object.incomes.map(item => {
        if (item.income_value % 1 != 0) {
            return (<td key={item.income_name}> {item.income_name}: &euro;{item.income_value.toFixed(2).toLocaleString()}</td>)
        }
        else {
            return (<td key={item.income_name}> {item.income_name}: &euro;{item.income_value.toLocaleString()}</td>)
        }
    })


    var dynamicCols = []
    for (var i = 0; i < bigger; i++) {
        if (debt_length > bigger) {
            dynamicCols.push(
                <tr key={i}>
                    <td key={i}></td>
                    {incomes[i]}
                </tr>
            )
        }
        else if (income_length > bigger) {
            dynamicCols.push(
                <tr key={i}>
                    {debts[i]}
                    <td key={i}></td>
                </tr>
            )
        }
        else {
            dynamicCols.push(
                <tr key={i}>
                    {debts[i]}
                    {incomes[i]}
                </tr>
            )
        }
    }

    const dti = getDTI(object);

    return (
        <div id="big_file">
            <h2>CASE ID: {object.id}</h2>
            <h2>Name on File: {object.name}</h2>
            <h2>Asking Price: &euro;{object.asking_price.toLocaleString()}</h2>
            <h2>AI Vaulated Price: &euro;{object.ai_valuated_price.toLocaleString()}</h2>
            <br></br>
            <div>
                <table align="center" id="breakdown_table">
                    <tbody>
                        <tr key="header">
                            <th>Debts</th>
                            <th>Incomes</th>
                        </tr>
                        {dynamicCols}
                        <tr key="footer">
                            <td colSpan="2" id="table_dti">DTI: {dti}%</td>
                        </tr>
                    </tbody>
                </table>
                <small>Risk Level: {getRisk(dti)}</small>
            </div>
        </div>
    );
}

export default BigFile;