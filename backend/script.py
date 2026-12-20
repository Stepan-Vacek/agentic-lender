import firebase_admin
import flask
from firebase_admin import credentials
from firebase_admin import firestore
from flask_cors import  CORS
from flask import request, jsonify
import json
import uuid
from pathlib import Path
import sys
sys.path.insert(0, '/home/api4gpgp/mortgage-agents')
JOBS_DIR = Path("/home/api4gpgp/mortgage-agents/jobs")
JOBS_DIR.mkdir(exist_ok=True)

# defines the connection with the real time database in firebase
CRED_DIR = Path("/home/api4gpgp/agentic-lender/WebApp/backend/credentials.json")
cred = credentials.Certificate(CRED_DIR)
firebase = firebase_admin.initialize_app(cred)
db = firestore.client()
#creates a local host instance of the flask
temp = flask.Flask(__name__)

@temp.route('/')
def index():
    return "welcome to command line"
@temp.route('/client', methods=['POST'])
def ADD_TABLE_CLIENT():
    client_ref = db.collection('client')
    id = request.json['id']
    client_ref.document(id).set(request.json)
    return jsonify({"success": True}), 200

@temp.route('/client', methods=['GET'])
def GET_TABLE_CLIENT():
    client_ref = db.collection('client').stream()
    client = [{**client.to_dict(), 'id': client.id} for client in client_ref]
    return jsonify(client)
@temp.route('/client/<client_id>', methods=['GET'])
def get_client(client_id):
    client_ref = db.collection('client').document(client_id).get()
    if client_ref.exists:
        return jsonify({**client_ref.to_dict(), 'id': client_ref.id})
    return jsonify({'message': 'client not found'}), 404

@temp.route('/client/<client_id>', methods=['PUT'])
def update_client(client_id):
    client_ref = db.collection('client')
    client_ref.document(client_id).update(request.json)
    return jsonify({"success": True}), 200

@temp.route('/client/<client_id>', methods=['DELETE'])
def delete_client(client_id):
    client_ref = db.collection('client').document(client_id)
    if client_ref.get().exists:
        client_ref.delete()
        return jsonify({'message': 'client deleted'}), 204
    return jsonify({'message': 'client not found'}), 404
@temp.route('/account_info', methods=['POST'])
def ADD_TABLE_account_info():
    client_ref = db.collection('account_info')
    id = request.json['id']
    client_ref.document(id).set(request.json)
    return jsonify({"success": True}), 200

@temp.route('/account_info', methods=['GET'])
def GET_TABLE_account_info():
    account_info_ref = db.collection('account_info').stream()
    account_info = [{**account_info.to_dict(), 'id': account_info.id} for account_info in account_info_ref]
    return jsonify(account_info)
@temp.route('/account_info/<account_info_id>', methods=['GET'])
def get_account_info(account_info_id):
    account_info_ref = db.collection('account_info').document(account_info_id).get()
    if account_info_ref.exists:
        return jsonify({**account_info_ref.to_dict(), 'id': account_info_ref.id})
    return jsonify({'message': 'account_info not found'}), 404

@temp.route('/account_info/<account_info_id>', methods=['PUT'])
def update_account_info(account_info_id):
    client_ref = db.collection('account_info')
    client_ref.document(account_info_id).update(request.json)
    return jsonify({"success": True}), 200

@temp.route('/account_info/<account_info_id>', methods=['DELETE'])
def delete_account_info(account_info_id):
    account_info_ref = db.collection('account_info').document(account_info_id)
    if account_info_ref.get().exists:
        account_info_ref.delete()
        return jsonify({'message': 'account_info deleted'}), 204
    return jsonify({'message': 'account_info not found'}), 404

@temp.route('/mortgage_records', methods=['POST'])
def ADD_TABLE_mortgage_records():
    client_ref = db.collection('mortgage_records')
    id = request.json['id']
    client_ref.document(id).set(request.json)
    return jsonify({"success": True}), 200

@temp.route('/mortgage_records', methods=['GET'])
def GET_TABLE_mortgage_records():
    mortgage_records_ref = db.collection('mortgage_records').stream()
    mortgage_records = [{**mortgage_records.to_dict(), 'id': mortgage_records.id} for mortgage_records in mortgage_records_ref]
    return jsonify(mortgage_records)
@temp.route('/mortgage_records/<mortgage_records_id>', methods=['GET'])
def get_mortgage_records(mortgage_records_id):
    mortgage_records_ref = db.collection('mortgage_records').document(mortgage_records_id).get()
    if mortgage_records_ref.exists:
        return jsonify({**mortgage_records_ref.to_dict(), 'id': mortgage_records_ref.id})
    return jsonify({'message': 'mortgage_records not found'}), 404

@temp.route('/mortgage_records/<mortgage_records_id>', methods=['PUT'])
def update_mortgage_records(mortgage_records_id):
    client_ref = db.collection('mortgage_records')
    client_ref.document(mortgage_records_id).update(request.json)
    return jsonify({"success": True}), 200

@temp.route('/mortgage_records/<mortgage_records_id>', methods=['DELETE'])
def delete_mortgage_records(mortgage_records_id):
    mortgage_records_ref = db.collection('mortgage_records').document(mortgage_records_id)
    if mortgage_records_ref.get().exists:
        mortgage_records_ref.delete()
        return jsonify({'message': 'mortgage_records deleted'}), 204
    return jsonify({'message': 'mortgage_records not found'}), 404

@temp.route('/web_users', methods=['POST'])
def ADD_TABLE_web_users():
    client_ref = db.collection('web_users')
    id = request.json['id']
    client_ref.document(id).set(request.json)
    return jsonify({"success": True}), 200

@temp.route('/web_users', methods=['GET'])
def GET_TABLE_web_users():
    web_users_ref = db.collection('web_users').stream()
    web_users = [{**web_users.to_dict(), 'id': web_users.id} for web_users in web_users_ref]
    return jsonify(web_users)
@temp.route('/web_users/<web_users_id>', methods=['GET'])
def get_web_users(web_users_id):
    web_users_ref = db.collection('web_users').document(web_users_id).get()
    if web_users_ref.exists:
        return jsonify({**web_users_ref.to_dict(), 'id': web_users_ref.id})
    return jsonify({'message': 'web_users not found'}), 404

@temp.route('/web_users/<web_users_id>', methods=['PUT'])
def update_web_users(web_users_id):
    client_ref = db.collection('web_users_id')
    client_ref.document(web_users_id).update(request.json)
    return jsonify({"success": True}), 200

@temp.route('/web_users/<web_users_id>', methods=['DELETE'])
def delete_web_users(web_users_id):
    web_users_ref = db.collection('web_users').document(web_users_id)
    if web_users_ref.get().exists:
        web_users_ref.delete()
        return jsonify({'message': 'web_users deleted'}), 204
    return jsonify({'message': 'web_users not found'}), 404

@temp.route('/reviews', methods=['POST'])
def ADD_TABLE_reviews():
    client_ref = db.collection('reviews')
    id = request.json['id']
    client_ref.document(id).set(request.json)
    return jsonify({"success": True}), 200

@temp.route('/reviews', methods=['GET'])
def GET_TABLE_reviews():
    reviews_ref = db.collection('reviews').stream()
    reviews = [{**reviews.to_dict(), 'id': reviews.id} for reviews in reviews_ref]
    return jsonify(reviews)
@temp.route('/reviews/<reviews_id>', methods=['GET'])
def get_reviews(reviews_id):
    reviews_ref = db.collection('reviews').document(reviews_id).get()
    if reviews_ref.exists:
        return jsonify({**reviews_ref.to_dict(), 'id': reviews.id})
    return jsonify({'message': 'reviews not found'}), 404

@temp.route('/reviews/<reviews_id>', methods=['PUT'])
def update_reviews(reviews_id):
    client_ref = db.collection('reviews_id')
    client_ref.document(reviews_id).update(request.json)
    return jsonify({"success": True}), 200

@temp.route('/reviews/<reviews_id>', methods=['DELETE'])
def delete_reviews(reviews_id):
    reviews_ref = db.collection('reviews').document(reviews_id)
    if reviews_ref.get().exists:
        reviews_ref.delete()
        return jsonify({'message': 'reviews deleted'}), 204
    return jsonify({'message': 'reviews not found'}), 404

# Running all the agents
@temp.route('/api/mortgage-assessment', methods=['POST'])
def mortgage_assessment():
    try:
        data = request.get_json()

        if not data:
            return jsonify({"error": "No input data provided"}), 400

        job_id = str(uuid.uuid4())

        job = {
            "job_id": job_id,
            "status": "queued",
            "input": data
        }

        job_path = JOBS_DIR / f"{job_id}.json"
        temp_path = JOBS_DIR / f"{job_id}.tmp"

        with open(temp_path, "w") as file:
            json.dump(job, file)

        temp_path.replace(job_path)

        return jsonify({
            "status": "queued",
            "job_id": job_id,
            "message": "Mortgage assessment submitted successfully."
        }), 202

    except Exception as e:
        return jsonify({
            "status": "error",
            "message": str(e)
        }), 500

@temp.route('/api/mortgage-assessment/<job_id>', methods=['GET'])
def get_mortgage_assessment(job_id):
    job_path = JOBS_DIR / f"{job_id}.json"

    if not job_path.exists():
        return jsonify({"error": "Job not found"}), 404

    try:
        with open(job_path, "r") as file:
            job = json.load(file)

        return jsonify(job), 200

    except Exception as e:
        return jsonify({
            "status": "error",
            "message": str(e)
        }), 500


app = temp
CORS(app)

if __name__ == '__main__':
    app.run(debug=True)
