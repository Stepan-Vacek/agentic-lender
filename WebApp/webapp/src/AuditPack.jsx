import { PDFDownloadLink, StyleSheet, Document, Page, Text } from '@react-pdf/renderer';

function AuditPack({user, file}) {
    const styles = StyleSheet.create({
        page: {
            padding: 48,
            fontSize: 11,
            lineHeight: 1.6,
            color: '#3f3f46',
        },
        header: {
            flexDirection: 'row',
            justifyContent: 'space-between',
            fontWeight: 'bold',
            fontSize: 15,
            borderBottomWidth: 1,
            borderBottomColor: '#e4e4e7',
            paddingBottom: 3,
            marginTop: 6,
            marginBottom: 12,
        },
        title: {
            fontSize: 26,
            color: '#18181b',
            marginTop: 40,
            paddingBottom: 20,
            borderBottomWidth: 3,
            borderBottomColor: '#e0301e',
        },
        line: {
            marginTop: 5,
        },
        superscript: {
            verticalAlign: 'sups',
        },
        paragraph: {
            marginTop: 20,
            marginBottom: 20,
        },
    });

    const auditPack = (
        <Document title="Audit Pack">
            <Page size="A4" style={styles.page}>

                <Text style={styles.title}>AUDIT PACK</Text>

                <Text style={styles.header}>General Information</Text>
                <Text style={styles.line}>Applicant Name: {file.name}</Text>
                <Text style={styles.line}>Underwriter Name: {user.fname} {user.lname}</Text>
                <Text style={styles.line}>Underwriter Bank: {user.company}</Text>
                <Text style={styles.line}>Date filed: {file.date_filed}</Text>
                <Text style={styles.line}>Date report generated: {new Date().toISOString().split("T")[0]}</Text>

                <Text style={styles.header}>Property General Information</Text>
                <Text style={styles.line}>Property Name/Address: {file.property.property_name}</Text>
                <Text style={styles.line}>County: {file.property.county} </Text>
                <Text style={styles.line}>Type of Property: {file.property.property_type} </Text>
                <Text style={styles.line}>Bathrooms: {file.property.bathroom_count} </Text>
                <Text style={styles.line}>Bedrooms: {file.property.bedroom_count} </Text>
                <Text style={styles.line}>Building Energy Rating: {file.property.ber_rating} </Text>
                <Text style={styles.line}>Square Metrage: {file.property.square_footage} m&#x00B2; </Text>

                <Text style={styles.header}>Applicant Financial Information</Text>
                <Text style={styles.line}>Monthly Income: &euro;{file.income.toLocaleString()} </Text>
                <Text style={styles.line}>Monthly Living Expenses: &euro;{file.living_expenses.toLocaleString()} </Text>
                <Text style={styles.line}>Expressed Mortgage Loan Value: &euro;{file.loan_amount.toLocaleString()} </Text>
                <Text style={styles.line}>Expressed Mortgage Term: {file.mortgage_term} Years </Text>
                <Text style={styles.line}>Monthly Debts: &euro;{file.debt.toLocaleString()} </Text>

            </Page>
            <Page size="A4" style={styles.page}>

                <Text style={styles.header}>Artificial Intelligence Result</Text>
                <Text style={styles.paragraph}>{file.ai_deliberation}</Text>

                <Text style={styles.title}>RESULT: {file.status}</Text>
            </Page>
        </Document>
    );

    if (user.type === "underwriter" && file.status != "APPLIED") {
        return (
            <PDFDownloadLink id="download-link" document={auditPack} fileName="audit-pack.pdf">
                {({ loading }) => (loading ? 'Preparing document...' : 'Download Audit Pack')}
            </PDFDownloadLink>
        );
    } else {
        return (null);
    } 
}

export default AuditPack;