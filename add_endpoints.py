import json

file_path = "D:/Workplace/Baithak/Backend/code/baithak-erp/Baithak-ERP-v2.postman_collection.json"

with open(file_path, 'r', encoding='utf-8') as f:
    data = json.load(f)

# The new endpoints to add
assign_permissions = {
    "name": "Assign Permissions",
    "request": {
        "method": "POST",
        "header": [
            {
                "key": "Content-Type",
                "value": "application/json"
            }
        ],
        "body": {
            "mode": "raw",
            "raw": "{\n  \"permissions\": [\"VIEW_REPORTS\", \"MANAGE_USERS\"]\n}"
        },
        "url": {
            "raw": "{{baseUrl}}/api/users/1/permissions/assign",
            "host": ["{{baseUrl}}"],
            "path": ["api", "users", "1", "permissions", "assign"]
        }
    }
}

revoke_permissions = {
    "name": "Revoke Permissions",
    "request": {
        "method": "POST",
        "header": [
            {
                "key": "Content-Type",
                "value": "application/json"
            }
        ],
        "body": {
            "mode": "raw",
            "raw": "{\n  \"permissions\": [\"VIEW_REPORTS\"]\n}"
        },
        "url": {
            "raw": "{{baseUrl}}/api/users/1/permissions/revoke",
            "host": ["{{baseUrl}}"],
            "path": ["api", "users", "1", "permissions", "revoke"]
        }
    }
}

user_folder = {
    "name": "User Permissions Management",
    "description": "Endpoints for granting granular permissions to specific users.",
    "item": [assign_permissions, revoke_permissions]
}

data['item'].append(user_folder)

with open(file_path, 'w', encoding='utf-8') as f:
    json.dump(data, f, indent=4)

print("Updated Postman collection successfully.")
