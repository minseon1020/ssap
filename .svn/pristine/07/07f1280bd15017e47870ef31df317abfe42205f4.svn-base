from flask import Flask, request, jsonify
from flask_cors import CORS
import requests
import io
import logging
import base64
import oracledb
import math
from PIL import Image

# ... (rest of imports)

# Configure Logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = Flask(__name__)
# Enable CORS for all routes with explicit support for credentials and various headers
CORS(app, resources={r"/api/*": {"origins": "*"}})

# V-World API Key (Use the one from your project)
VWORLD_API_KEY = "CB8AD860-54AC-3021-ACA6-78942D903EB2"

# User's AI Model URL
AI_MODEL_URL = "http://192.168.0.47:5000/api/predict"

# Oracle DB Configuration
ORACLE_CONFIG = {
    "user": "sunny2",
    "password": "oracle",
    "dsn": "192.168.0.47:1521/xe"
}

def get_db_connection():
    try:
        conn = oracledb.connect(
            user=ORACLE_CONFIG["user"],
            password=ORACLE_CONFIG["password"],
            dsn=ORACLE_CONFIG["dsn"]
        )
        return conn
    except Exception as e:
        logger.error(f"Oracle DB Connection Error: {e}")
        return None

import math
from PIL import Image

# ... (Previous imports)

def deg2num(lat_deg, lon_deg, zoom):
    lat_rad = math.radians(lat_deg)
    n = 2.0 ** zoom
    xtile = int((lon_deg + 180.0) / 360.0 * n)
    ytile = int((1.0 - math.asinh(math.tan(lat_rad)) / math.pi) / 2.0 * n)
    return xtile, ytile

def num2deg(xtile, ytile, zoom):
    n = 2.0 ** zoom
    lon_deg = xtile / n * 360.0 - 180.0
    lat_rad = math.atan(math.sinh(math.pi * (1 - 2 * ytile / n)))
    lat_deg = math.degrees(lat_rad)
    return lat_deg, lon_deg


def get_vworld_image(lat, lon):
    # --- WMTS Tile Stitching System (Zoom 19) ---
    ZOOM = 19
    TILE_SIZE = 256
    
    # 1. Calculate Center Tile
    center_x, center_y = deg2num(lat, lon, ZOOM)
    
    # 2. Fetch 3x3 Grid
    canvas = Image.new('RGB', (TILE_SIZE * 3, TILE_SIZE * 3))
    base_url = "http://api.vworld.kr/req/wmts/1.0.0"
    headers = { "Referer": "http://localhost:8000/" }

    for i, tx in enumerate(range(center_x - 1, center_x + 2)):
        for j, ty in enumerate(range(center_y - 1, center_y + 2)):
            url = f"{base_url}/{VWORLD_API_KEY}/Satellite/{ZOOM}/{ty}/{tx}.jpeg"
            try:
                res = requests.get(url, headers=headers, timeout=5)
                if res.status_code == 200:
                    tile_img = Image.open(io.BytesIO(res.content))
                    canvas.paste(tile_img, (i * TILE_SIZE, j * TILE_SIZE))
                else:
                    logger.error(f"Tile fetch failed: {res.status_code} {url}")
            except Exception as e:
                logger.error(f"Tile error: {e}")

    # 3. Crop 512x512 Center
    def latlon_to_pixel(l, lo, z):
        sin_phi = math.sin(l * math.pi / 180)
        norm_x = (lo + 180) / 360 * (2**z) * 256
        norm_y = (0.5 - math.log((1 + sin_phi) / (1 - sin_phi)) / (4 * math.pi)) * (2**z) * 256
        return norm_x, norm_y

    tgt_px, tgt_py = latlon_to_pixel(lat, lon, ZOOM)
    
    origin_px = (center_x - 1) * 256
    origin_py = (center_y - 1) * 256
    
    local_x = tgt_px - origin_px
    local_y = tgt_py - origin_py
    
    crop_size = 512
    left = local_x - (crop_size / 2)
    top = local_y - (crop_size / 2)
    right = left + crop_size
    bottom = top + crop_size
    
    final_img = canvas.crop((left, top, right, bottom))
    
    # Calculate Geographic Bounds
    def pixel_to_latlon(px, py, z):
        lon_deg = (px / (256 * 2**z)) * 360.0 - 180.0
        n = math.pi - 2.0 * math.pi * py / (256 * 2**z)
        lat_deg = 180.0 / math.pi * math.atan(0.5 * (math.exp(n) - math.exp(-n)))
        return lat_deg, lon_deg

    g_left = origin_px + left
    g_right = origin_px + right
    g_top = origin_py + top
    g_bottom = origin_py + bottom
    
    v_top_lat, v_left_lon = pixel_to_latlon(g_left, g_top, ZOOM)
    v_bottom_lat, v_right_lon = pixel_to_latlon(g_right, g_bottom, ZOOM)
    
    view_bbox = {
        "min_lat": v_bottom_lat,
        "min_lon": v_left_lon,
        "max_lat": v_top_lat,
        "max_lon": v_right_lon
    }

    # Prepare Bytes
    img_byte_arr = io.BytesIO()
    final_img.save(img_byte_arr, format='JPEG')
    img_byte_arr.seek(0)
    
    img_base64_str = base64.b64encode(img_byte_arr.getvalue()).decode('utf-8')
    
    return img_byte_arr, img_base64_str, view_bbox

@app.route('/api/fetch_image', methods=['POST'])
def fetch_image():
    try:
        data = request.json
        lat = float(data.get('lat'))
        lon = float(data.get('lon'))
        
        _, img_base64_str, view_bbox = get_vworld_image(lat, lon)
        
        return jsonify({
            "image_base64": img_base64_str,
            "view_bbox": view_bbox
        })
    except Exception as e:
        logger.exception("Fetch Image Error")
        return jsonify({"error": str(e)}), 500

@app.route('/api/analyze_coord', methods=['POST'])
def analyze_coord():
    data = request.json
    lat = data.get('lat')
    lon = data.get('lon')
    input_base64 = data.get('image_base64') # Optional: Directly provided image

    print(f"Analyze Request: {lat}, {lon}, HasImage={bool(input_base64)}")

    if not lat or not lon:
         return jsonify({"error": "Missing lat/lon"}), 400

    try:
        img_byte_arr = None
        img_base64_str = None
        view_bbox = None

        if input_base64:
            # Decode provided base64
            # might have prefix "data:image/jpeg;base64,"
            if "," in input_base64:
                input_base64 = input_base64.split(",")[1]
            
            image_data = base64.b64decode(input_base64)
            # Create PIL Image from bytes
            pil_image = Image.open(io.BytesIO(image_data)).convert("RGB")
            
            # Convert PIL Image back to bytes for AI model
            img_byte_arr = io.BytesIO()
            pil_image.save(img_byte_arr, format='JPEG')
            img_byte_arr.seek(0)

            # Use the provided base64 string for response payload
            img_base64_str = input_base64
            
            # If an image is provided, we don't have a new bbox from V-World.
            # We can optionally try to parse it from the request or leave it None.
            # For now, we'll leave it None if not fetched from V-World.
            view_bbox = data.get('view_bbox') # Try to get bbox if provided with image
            if not view_bbox and lat and lon: # If no bbox provided, but lat/lon are, create a dummy bbox
                view_bbox = {
                    "min_lat": float(lat) - 0.001, "min_lon": float(lon) - 0.001,
                    "max_lat": float(lat) + 0.001, "max_lon": float(lon) + 0.001
                }

        else:
            # Fetch from V-World
            img_byte_arr, img_base64_str, view_bbox = get_vworld_image(float(lat), float(lon))
        
        response_payload = {
            "view_bbox": view_bbox,
            "image_base64": img_base64_str
        }
        
        files = {'image': ('roof_capture.jpg', img_byte_arr, 'image/jpeg')}
        
        ai_res = requests.post(AI_MODEL_URL, files=files, timeout=30)
        
        if ai_res.status_code == 200:
            result = ai_res.json()
            
            # Debug: Check instances structure
            if 'instances' in result and len(result['instances']) > 0:
                inst0 = result['instances'][0]
                has_seg = 'segmentation' in inst0
                has_bbox = 'rois' in inst0
                print(f"AI Response: {len(result['instances'])} instances. Has Seg: {has_seg}, Has BBox: {has_bbox}")
                # if has_bbox and not has_seg:
                #    print("WARNING: Segmentation missing, falling back to BBox in frontend likely.")
            else:
                print("AI Response: No instances found.")

            result.update(response_payload)
            return jsonify(result)
        else:
            return jsonify({"error": "AI Error", "details": ai_res.text}), 502

    except Exception as e:
        logger.exception("Analysis Error")
        return jsonify({"error": str(e)}), 500

@app.route('/api/panels', methods=['GET'])
def get_panels():
    conn = get_db_connection()
    if not conn:
        return jsonify({"error": "Database connection failed"}), 500
    
    try:
        cursor = conn.cursor()
        # Fetching from panel_info table
        query = "SELECT pnl_id, pnl_name, pnl_power, pnl_eff FROM panel_info"
        cursor.execute(query)
        
        panels = []
        for row in cursor:
            # Power(W) / (Eff * 1000) = Area (m2)
            power = float(row[2])
            eff = float(row[3])
            area = power / (eff * 1000) if eff > 0 else 2.0 # Fallback 2m2
            
            panels.append({
                "id": row[0],
                "name": row[1],
                "power": power,
                "eff": eff,
                "area": round(area, 3)
            })
        
        cursor.close()
        conn.close()
        return jsonify(panels)
    except Exception as e:
        logger.error(f"Error fetching panels: {e}")
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    print("=========================================")
    print(" Starting AI Bridge Server on port 5001 ")
    print("=========================================")
    print(f" * Proxying to AI Model: {AI_MODEL_URL}")
    print(" * V-World Key: configured")
    print(" * Ready to accept requests at /api/analyze_coord")
    app.run(host='0.0.0.0', port=5001, debug=True)
