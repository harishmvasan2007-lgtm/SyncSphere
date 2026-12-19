import os
from PIL import Image, ImageDraw, ImageFont

WIDTH = 2400
HEIGHT = 1350

img = Image.new('RGB', (WIDTH, HEIGHT), color='#F8FAFC')
draw = ImageDraw.Draw(img)

# Helper to load fonts
def get_font(size, bold=False):
    font_name = 'segoeuib.ttf' if bold else 'segoeui.ttf'
    font_path = os.path.join(r'C:\Windows\Fonts', font_name)
    if not os.path.exists(font_path):
        font_name = 'arialbd.ttf' if bold else 'arial.ttf'
        font_path = os.path.join(r'C:\Windows\Fonts', font_name)
    return ImageFont.truetype(font_path, size)

font_header = get_font(46, bold=True)
font_sub = get_font(23, bold=False)
font_tier_title = get_font(26, bold=True)
font_tier_sub = get_font(18, bold=False)
font_block_title = get_font(21, bold=True)
font_block_tech = get_font(16, bold=True)
font_comp_title = get_font(17, bold=True)
font_comp_desc = get_font(15, bold=False)
font_badge = get_font(18, bold=True)
font_channel = get_font(16, bold=True)
font_pillar_title = get_font(20, bold=True)
font_pillar_desc = get_font(16, bold=False)

# =========================================================================
# 1. TOP HEADER BANNER
# =========================================================================
header_box = (60, 40, WIDTH - 60, 160)
draw.rounded_rectangle(header_box, radius=18, fill='#0F172A')
draw.rounded_rectangle((60, 40, 76, 160), radius=6, fill='#3B82F6')

draw.text((100, 58), 'SyncSphere: End-to-End System Architecture', font=font_header, fill='#FFFFFF')
draw.text((100, 115), 'Client-Server Architecture: Offline-First Android Client, Resilient WorkManager, Flask REST API & Central Database', font=font_sub, fill='#94A3B8')

# Tag badge on top right
tag_box = (WIDTH - 460, 68, WIDTH - 90, 132)
draw.rounded_rectangle(tag_box, radius=12, fill='#1E293B', outline='#3B82F6', width=2)
draw.text((WIDTH - 440, 84), 'SYSTEM ARCHITECTURE • CORE', font=font_badge, fill='#60A5FA')

# =========================================================================
# 2. CLIENT TIER (LEFT CONTAINER)
# =========================================================================
client_x1, client_y1 = 60, 180
client_x2, client_y2 = 1420, 1050

# Client Tier Background Container
draw.rounded_rectangle((client_x1 + 4, client_y1 + 4, client_x2 + 4, client_y2 + 4), radius=20, fill='#E2E8F0')
draw.rounded_rectangle((client_x1, client_y1, client_x2, client_y2), radius=20, fill='#FFFFFF', outline='#CBD5E1', width=2)

# Client Tier Header Strip
draw.rounded_rectangle((client_x1, client_y1, client_x2, client_y1 + 60), radius=20, fill='#EFF6FF')
draw.rectangle((client_x1, client_y1 + 40, client_x2, client_y1 + 60), fill='#EFF6FF')
draw.rounded_rectangle((client_x1, client_y1, client_x2, client_y1 + 6), radius=3, fill='#2563EB')

draw.text((client_x1 + 25, client_y1 + 16), 'MOBILE CLIENT TIER (Android Offline-First Architecture)', font=font_tier_title, fill='#1E3A8A')
draw.text((client_x1 + 860, client_y1 + 20), 'Platform: Kotlin • Jetpack Compose • Room ORM • WorkManager', font=font_tier_sub, fill='#3B82F6')

# -------------------------------------------------------------------------
# Sub-block 1: UI Presentation Layer (Jetpack Compose & Material 3)
# -------------------------------------------------------------------------
ui_y1 = 255
ui_y2 = 385
draw.rounded_rectangle((client_x1 + 20, ui_y1, client_x2 - 20, ui_y2), radius=14, fill='#F8FAFC', outline='#BFDBFE', width=2)

# Label
draw.rounded_rectangle((client_x1 + 35, ui_y1 - 12, client_x1 + 430, ui_y1 + 16), radius=6, fill='#2563EB')
draw.text((client_x1 + 45, ui_y1 - 10), '1. UI PRESENTATION LAYER (Jetpack Compose)', font=get_font(15, bold=True), fill='#FFFFFF')

ui_chips = [
    ('HomeScreen & Dashboard', 'Inspection stats, dynamic network status banner, quick actions'),
    ('Add / Edit Record UI', 'Field inputs, category picker, Draft vs. Submit actions'),
    ('My Records Screen', 'Search, category filters, real-time list with SyncStatus chips'),
    ('Conflict Resolution UI', 'Side-by-side diff: Local changes vs. Server remote version'),
    ('Sync Activity & History', 'Live sync timeline, audit logs, manual "Force Sync" trigger')
]

chip_w = (client_x2 - client_x1 - 40 - 24 - 4 * 14) // 5
chip_h = 82
chip_y = ui_y1 + 30

for idx, (title, desc) in enumerate(ui_chips):
    cx = client_x1 + 32 + idx * (chip_w + 14)
    draw.rounded_rectangle((cx, chip_y, cx + chip_w, chip_y + chip_h), radius=10, fill='#FFFFFF', outline='#93C5FD', width=1)
    # top accent
    draw.rounded_rectangle((cx, chip_y, cx + chip_w, chip_y + 4), radius=2, fill='#3B82F6')
    draw.text((cx + 10, chip_y + 12), title, font=font_comp_title, fill='#0F172A')
    
    # wrap desc
    words = desc.split()
    lines = []
    curr = ''
    for w in words:
        test = curr + (' ' if curr else '') + w
        if font_comp_desc.getbbox(test)[2] > (chip_w - 20):
            lines.append(curr)
            curr = w
        else:
            curr = test
    if curr: lines.append(curr)
    
    dy = chip_y + 36
    for l in lines[:2]:
        draw.text((cx + 10, dy), l, font=font_comp_desc, fill='#64748B')
        dy += 19

# -------------------------------------------------------------------------
# Sub-block 2: Presentation & Domain Layer (MVVM & State Machine)
# -------------------------------------------------------------------------
mvvm_y1 = 405
mvvm_y2 = 535
draw.rounded_rectangle((client_x1 + 20, mvvm_y1, client_x2 - 20, mvvm_y2), radius=14, fill='#F8FAFC', outline='#CBD5E1', width=2)

draw.rounded_rectangle((client_x1 + 35, mvvm_y1 - 12, client_x1 + 450, mvvm_y1 + 16), radius=6, fill='#475569')
draw.text((client_x1 + 45, mvvm_y1 - 10), '2. DOMAIN & STATE MANAGEMENT (MVVM Architecture)', font=get_font(15, bold=True), fill='#FFFFFF')

mvvm_chips = [
    ('ViewModels (StateFlow)', 'HomeViewModel, AddRecordViewModel, ConflictViewModel, SyncViewModel'),
    ('Domain Models', 'InspectionRecord (title, location, timestamps, versions, conflict payload)'),
    ('SyncStatus State Machine', 'Lifecycle states: DRAFT • PENDING_SYNC • SYNCED • FAILED • CONFLICT'),
    ('Audit Log Domain Model', 'SyncLogItem: Captures operation, status, timestamp, and diagnostic details')
]

m_chip_w = (client_x2 - client_x1 - 40 - 24 - 3 * 16) // 4
m_chip_y = mvvm_y1 + 30

for idx, (title, desc) in enumerate(mvvm_chips):
    cx = client_x1 + 32 + idx * (m_chip_w + 16)
    draw.rounded_rectangle((cx, m_chip_y, cx + m_chip_w, m_chip_y + chip_h), radius=10, fill='#FFFFFF', outline='#94A3B8', width=1)
    draw.rounded_rectangle((cx, m_chip_y, cx + m_chip_w, m_chip_y + 4), radius=2, fill='#64748B')
    draw.text((cx + 12, m_chip_y + 12), title, font=font_comp_title, fill='#0F172A')
    
    words = desc.split()
    lines = []
    curr = ''
    for w in words:
        test = curr + (' ' if curr else '') + w
        if font_comp_desc.getbbox(test)[2] > (m_chip_w - 24):
            lines.append(curr)
            curr = w
        else:
            curr = test
    if curr: lines.append(curr)
    
    dy = m_chip_y + 36
    for l in lines[:2]:
        draw.text((cx + 12, dy), l, font=font_comp_desc, fill='#64748B')
        dy += 19

# -------------------------------------------------------------------------
# Sub-block 3: Local Persistence Layer (Room DB & SQLite) [Left Column]
# -------------------------------------------------------------------------
pers_x1 = client_x1 + 20
pers_x2 = client_x1 + 655
pers_y1 = 555
pers_y2 = 1030

draw.rounded_rectangle((pers_x1, pers_y1, pers_x2, pers_y2), radius=14, fill='#F0FDF4', outline='#86EFAC', width=2)
draw.rounded_rectangle((pers_x1 + 15, pers_y1 - 12, pers_x1 + 420, pers_y1 + 16), radius=6, fill='#16A34A')
draw.text((pers_x1 + 25, pers_y1 - 10), '3. LOCAL PERSISTENCE LAYER (Room ORM)', font=get_font(15, bold=True), fill='#FFFFFF')

room_boxes = [
    ('InspectionRepository', 'Single Source of Truth', 'Mediates all database queries. Emits reactive Kotlin Coroutine Flow<List<Record>> streams directly to UI ViewModels.'),
    ('Data Access Objects (DAOs)', 'InspectionRecordDao & SyncLogDao', 'Room interface with compile-time SQL verification. Handles @Insert, @Update, @Query, soft deletion, and pending records retrieval.'),
    ('Type Converters & Entities', 'InspectionRecordEntity & SyncLogEntity', 'Maps SQLite tables to Kotlin data classes with UUIDs, localVersion, serverVersion, and conflict payload fields.'),
    ('On-Device SQLite Database', 'syncsphere_database (Flash Storage)', '100% Offline execution. ACID transactions ensure complete crash resilience and zero data loss in remote areas.')
]

ry = pers_y1 + 28
for title, sub, desc in room_boxes:
    draw.rounded_rectangle((pers_x1 + 15, ry, pers_x2 - 15, ry + 100), radius=10, fill='#FFFFFF', outline='#BBF7D0', width=1)
    draw.rounded_rectangle((pers_x1 + 15, ry, pers_x2 - 15, ry + 4), radius=2, fill='#16A34A')
    draw.text((pers_x1 + 25, ry + 10), title, font=font_comp_title, fill='#14532D')
    draw.text((pers_x1 + 25, ry + 32), sub, font=get_font(14, bold=True), fill='#16A34A')
    
    words = desc.split()
    lines = []
    curr = ''
    for w in words:
        test = curr + (' ' if curr else '') + w
        if font_comp_desc.getbbox(test)[2] > (pers_x2 - pers_x1 - 50):
            lines.append(curr)
            curr = w
        else:
            curr = test
    if curr: lines.append(curr)
    
    dy = ry + 54
    for l in lines[:2]:
        draw.text((pers_x1 + 25, dy), l, font=font_comp_desc, fill='#475569')
        dy += 19
    ry += 114

# -------------------------------------------------------------------------
# Sub-block 4: Background Sync & Network Engine [Right Column]
# -------------------------------------------------------------------------
sync_x1 = client_x1 + 685
sync_x2 = client_x2 - 20
sync_y1 = 555
sync_y2 = 1030

draw.rounded_rectangle((sync_x1, sync_y1, sync_x2, sync_y2), radius=14, fill='#F0F9FF', outline='#7DD3FC', width=2)
draw.rounded_rectangle((sync_x1 + 15, sync_y1 - 12, sync_x1 + 450, sync_y1 + 16), radius=6, fill='#0284C7')
draw.text((sync_x1 + 25, sync_y1 - 10), '4. CONNECTIVITY & BACKGROUND SYNC ENGINE', font=get_font(15, bold=True), fill='#FFFFFF')

sync_boxes = [
    ('NetworkConnectivityObserver', 'ConnectivityManager & NetworkCallback', 'Listens to Android OS network status (Wi-Fi, Cellular, Airplane mode). Emits live online/offline state via callbackFlow with zero polling.'),
    ('SyncManager & Work Scheduler', 'Job Scheduler & Constraint Dispatcher', 'Schedules one-time immediate sync and periodic 15-min background jobs. Enforces NetworkType.CONNECTED constraints and task deduplication.'),
    ('Android Jetpack WorkManager', 'SyncWorker (Dispatchers.IO Coroutine)', 'Guaranteed execution even across app exits and device reboots. Queries pending records, handles batch upload, and executes exponential backoff.'),
    ('Client Conflict Handler', 'Detection & Resolution Dispatcher', 'Detects HTTP 409 collisions, parses server version differences, applies local rule heuristics, or routes to ConflictResolutionScreen.')
]

sy = sync_y1 + 28
for title, sub, desc in sync_boxes:
    draw.rounded_rectangle((sync_x1 + 15, sy, sync_x2 - 15, sy + 100), radius=10, fill='#FFFFFF', outline='#BAE6FD', width=1)
    draw.rounded_rectangle((sync_x1 + 15, sy, sync_x2 - 15, sy + 4), radius=2, fill='#0284C7')
    draw.text((sync_x1 + 25, sy + 10), title, font=font_comp_title, fill='#0369A1')
    draw.text((sync_x1 + 25, sy + 32), sub, font=get_font(14, bold=True), fill='#0284C7')
    
    words = desc.split()
    lines = []
    curr = ''
    for w in words:
        test = curr + (' ' if curr else '') + w
        if font_comp_desc.getbbox(test)[2] > (sync_x2 - sync_x1 - 50):
            lines.append(curr)
            curr = w
        else:
            curr = test
    if curr: lines.append(curr)
    
    dy = sy + 54
    for l in lines[:2]:
        draw.text((sync_x1 + 25, dy), l, font=font_comp_desc, fill='#475569')
        dy += 19
    sy += 114

# =========================================================================
# 3. NETWORK / TRANSPORT INTERCONNECT (CENTER CHANNEL)
# =========================================================================
net_x1 = 1445
net_x2 = 1565
net_y1 = 180
net_y2 = 1050

draw.rounded_rectangle((net_x1, net_y1, net_x2, net_y2), radius=16, fill='#F8FAFC', outline='#E2E8F0', width=2)

# Central title
draw.text((net_x1 + 14, net_y1 + 16), 'NETWORK', font=get_font(18, bold=True), fill='#475569')
draw.text((net_x1 + 16, net_y1 + 40), 'CHANNEL', font=get_font(15, bold=True), fill='#94A3B8')

# Network protocol badges
net_badges = [
    ('Wi-Fi / 4G / 5G', 'Connectivity', '#2563EB', '#EFF6FF'),
    ('REST API', 'JSON Payloads', '#0D9488', '#F0FDFA'),
    ('Retrofit 2', 'OkHttp Client', '#0284C7', '#F0F9FF'),
    ('POST /sync', 'Batch Upload', '#16A34A', '#F0FDF4'),
    ('GET /records', 'Delta Fetch', '#7C3AED', '#F5F3FF'),
    ('HTTP 409', 'Conflict Signal', '#E11D48', '#FFF1F2')
]

by = net_y1 + 80
for title, sub, col, bg in net_badges:
    draw.rounded_rectangle((net_x1 + 8, by, net_x2 - 8, by + 68), radius=8, fill=bg, outline=col, width=1)
    draw.text((net_x1 + 14, by + 12), title, font=get_font(14, bold=True), fill=col)
    draw.text((net_x1 + 14, by + 36), sub, font=get_font(12, bold=False), fill='#475569')
    by += 82

# Directional interconnect arrows
# Arrow 1: Client to Server (Upload)
draw.line((sync_x2 + 2, 700, net_x1 + 5, 700), fill='#0284C7', width=4)
draw.line((net_x2 - 5, 700, 1590, 700), fill='#0284C7', width=4)
draw.polygon([(1595, 700), (1583, 693), (1583, 707)], fill='#0284C7')

# Arrow 2: Server to Client (Response & Delta Pull)
draw.line((1590, 770, net_x2 - 5, 770), fill='#0D9488', width=4)
draw.line((net_x1 + 5, 770, sync_x2 + 2, 770), fill='#0D9488', width=4)
draw.polygon([(sync_x2 - 5, 770), (sync_x2 + 7, 763), (sync_x2 + 7, 777)], fill='#0D9488')

draw.text((net_x1 + 15, 675), 'SYNC PUSH ▶', font=get_font(13, bold=True), fill='#0284C7')
draw.text((net_x1 + 15, 782), '◀ DELTA PULL', font=get_font(13, bold=True), fill='#0D9488')

# =========================================================================
# 4. BACKEND SERVER TIER (RIGHT CONTAINER)
# =========================================================================
server_x1, server_y1 = 1590, 180
server_x2, server_y2 = 2340, 1050

draw.rounded_rectangle((server_x1 + 4, server_y1 + 4, server_x2 + 4, server_y2 + 4), radius=20, fill='#E2E8F0')
draw.rounded_rectangle((server_x1, server_y1, server_x2, server_y2), radius=20, fill='#FFFFFF', outline='#CBD5E1', width=2)

# Server Header Strip
draw.rounded_rectangle((server_x1, server_y1, server_x2, server_y1 + 60), radius=20, fill='#F0FDFA')
draw.rectangle((server_x1, server_y1 + 40, server_x2, server_y1 + 60), fill='#F0FDFA')
draw.rounded_rectangle((server_x1, server_y1, server_x2, server_y1 + 6), radius=3, fill='#0D9488')

draw.text((server_x1 + 25, server_y1 + 16), 'BACKEND SERVER TIER (Cloud Central Service)', font=font_tier_title, fill='#115E59')
draw.text((server_x1 + 25, server_y1 + 42), 'Technology: Python Flask REST API • Relational Database (MySQL / SQLite)', font=get_font(14, bold=False), fill='#0D9488')

# -------------------------------------------------------------------------
# Sub-block S1: API Gateway & Service Layer (Flask)
# -------------------------------------------------------------------------
api_y1 = 255
api_y2 = 480
draw.rounded_rectangle((server_x1 + 20, api_y1, server_x2 - 20, api_y2), radius=14, fill='#F8FAFC', outline='#99F6E4', width=2)
draw.rounded_rectangle((server_x1 + 35, api_y1 - 12, server_x1 + 420, api_y1 + 16), radius=6, fill='#0D9488')
draw.text((server_x1 + 45, api_y1 - 10), '1. FLASK REST API ROUTING & GATEWAY', font=get_font(15, bold=True), fill='#FFFFFF')

api_boxes = [
    ('POST /api/records/sync', 'Batch Sync Ingestion', 'Receives batch records from mobile workers. Validates JSON payload schemas and atomic multi-record inserts.'),
    ('GET /api/records & Delta', 'Record Retrieval Engine', 'Returns centralized records list. Supports incremental delta updates based on last synchronization timestamp.'),
    ('PUT /api/records/<id>', 'Atomic Record Update', 'Verifies optimistic concurrency tags. Triggers conflict check before committing changes to master tables.')
]

ay = api_y1 + 24
for ep, tag, desc in api_boxes:
    draw.rounded_rectangle((server_x1 + 30, ay, server_x2 - 30, ay + 64), radius=8, fill='#FFFFFF', outline='#CCFBF1', width=1)
    draw.rounded_rectangle((server_x1 + 30, ay, server_x2 - 30, ay + 3), radius=2, fill='#0D9488')
    draw.text((server_x1 + 40, ay + 8), ep, font=font_comp_title, fill='#0F172A')
    draw.text((server_x1 + 340, ay + 8), tag, font=get_font(13, bold=True), fill='#0D9488')
    draw.text((server_x1 + 40, ay + 34), desc, font=font_comp_desc, fill='#64748B')
    ay += 72

# -------------------------------------------------------------------------
# Sub-block S2: Business Logic & Conflict Engine
# -------------------------------------------------------------------------
eng_y1 = 500
eng_y2 = 765
draw.rounded_rectangle((server_x1 + 20, eng_y1, server_x2 - 20, eng_y2), radius=14, fill='#F8FAFC', outline='#CBD5E1', width=2)
draw.rounded_rectangle((server_x1 + 35, eng_y1 - 12, server_x1 + 460, eng_y1 + 16), radius=6, fill='#7C3AED')
draw.text((server_x1 + 45, eng_y1 - 10), '2. CONFLICT DETECTION & RESOLUTION ENGINE', font=get_font(15, bold=True), fill='#FFFFFF')

eng_boxes = [
    ('Optimistic Concurrency Detector', 'Version Verification', 'Compares incoming client version against current server_version. If server_version > client_version, halts overwrite and raises HTTP 409.'),
    ('Automated Three-Way Merger', 'Field Heuristics Engine', 'Examines discrete field modifications (location, category, title). Merges non-overlapping edits automatically and logs consensus outcome.'),
    ('Resolution & History Coordinator', 'Audit & Version Increment', 'Coordinates manual user resolutions, increments master version counter, and persists synchronization history across all mobile agents.')
]

ey = eng_y1 + 24
for ep, tag, desc in eng_boxes:
    draw.rounded_rectangle((server_x1 + 30, ey, server_x2 - 30, ey + 76), radius=8, fill='#FFFFFF', outline='#DDD6FE', width=1)
    draw.rounded_rectangle((server_x1 + 30, ey, server_x2 - 30, ey + 3), radius=2, fill='#7C3AED')
    draw.text((server_x1 + 40, ey + 8), ep, font=font_comp_title, fill='#4C1D95')
    draw.text((server_x1 + 380, ey + 8), tag, font=get_font(13, bold=True), fill='#7C3AED')
    
    words = desc.split()
    lines = []
    curr = ''
    for w in words:
        test = curr + (' ' if curr else '') + w
        if font_comp_desc.getbbox(test)[2] > (server_x2 - server_x1 - 90):
            lines.append(curr)
            curr = w
        else:
            curr = test
    if curr: lines.append(curr)
    
    dy = ey + 34
    for l in lines[:2]:
        draw.text((server_x1 + 40, dy), l, font=font_comp_desc, fill='#64748B')
        dy += 19
    ey += 84

# -------------------------------------------------------------------------
# Sub-block S3: Central Database Storage Tier
# -------------------------------------------------------------------------
db_y1 = 785
db_y2 = 1030
draw.rounded_rectangle((server_x1 + 20, db_y1, server_x2 - 20, db_y2), radius=14, fill='#F0FDF4', outline='#86EFAC', width=2)
draw.rounded_rectangle((server_x1 + 35, db_y1 - 12, server_x1 + 430, db_y1 + 16), radius=6, fill='#16A34A')
draw.text((server_x1 + 45, db_y1 - 10), '3. CENTRAL DATABASE TIER (MySQL / SQLite)', font=get_font(15, bold=True), fill='#FFFFFF')

db_tables = [
    ('server_records Table', 'Master storage of all shared inspection records, descriptions, locations, categories, and sync metadata.'),
    ('record_versions Table', 'Historical version audit log tracking timestamped revisions, inspector IDs, and applied resolutions.'),
    ('ACID Multi-Device Consistency', 'Relational integrity guarantees consistent view across all distributed mobile devices.')
]

dby = db_y1 + 24
for tbl, desc in db_tables:
    draw.rounded_rectangle((server_x1 + 30, dby, server_x2 - 30, dby + 64), radius=8, fill='#FFFFFF', outline='#BBF7D0', width=1)
    draw.rounded_rectangle((server_x1 + 30, dby, server_x2 - 30, dby + 3), radius=2, fill='#16A34A')
    draw.text((server_x1 + 40, dby + 8), tbl, font=font_comp_title, fill='#14532D')
    draw.text((server_x1 + 40, dby + 34), desc, font=font_comp_desc, fill='#475569')
    dby += 72

# =========================================================================
# 5. BOTTOM ARCHITECTURAL PILLARS (4 HIGHLIGHT CARDS)
# =========================================================================
pillar_top = 1070
pillar_h = 240
pillar_w = (WIDTH - 120 - 3 * 28) // 4

pillars = [
    {
        'num': 'PILLAR 01',
        'title': 'Offline-First Autonomy',
        'tech': 'Room ORM & Local SQLite',
        'color': '#2563EB',
        'desc': 'All inspection record CRUD operations execute directly against on-device SQLite storage. Field inspectors work at full speed with zero loading spinners or network stalls.'
    },
    {
        'num': 'PILLAR 02',
        'title': 'Connectivity-Aware Sync',
        'tech': 'WorkManager & OS Callbacks',
        'color': '#0284C7',
        'desc': 'Event-driven NetworkCallback senses connection restoration without battery drain. Jetpack WorkManager automatically executes resilient batch synchronizations with exponential backoff.'
    },
    {
        'num': 'PILLAR 03',
        'title': 'Dual-Layer Conflict Engine',
        'tech': 'OCC & Side-by-Side Diff UI',
        'color': '#7C3AED',
        'desc': 'Optimistic concurrency control detects concurrent multi-user edits. Merges non-overlapping fields automatically and provides an interactive side-by-side visual diff for manual decisions.'
    },
    {
        'num': 'PILLAR 04',
        'title': 'Central Data Governance',
        'tech': 'Flask REST API & Relational DB',
        'color': '#0D9488',
        'desc': 'Central Flask backend coordinates all distributed mobile clients, maintains authoritative master versions, validates schemas, and captures end-to-end audit logs for complete traceability.'
    }
]

for idx, p in enumerate(pillars):
    px = 60 + idx * (pillar_w + 28)
    py = pillar_top
    draw.rounded_rectangle((px + 3, py + 3, px + pillar_w + 3, py + pillar_h + 3), radius=16, fill='#E2E8F0')
    draw.rounded_rectangle((px, py, px + pillar_w, py + pillar_h), radius=16, fill='#FFFFFF', outline='#CBD5E1', width=2)
    # top accent
    draw.rounded_rectangle((px, py, px + pillar_w, py + 6), radius=3, fill=p['color'])
    
    # badge
    draw.rounded_rectangle((px + 20, py + 18, px + 120, py + 42), radius=6, fill=p['color'])
    draw.text((px + 28, py + 22), p['num'], font=get_font(13, bold=True), fill='#FFFFFF')
    draw.text((px + 130, py + 22), p['tech'], font=get_font(14, bold=True), fill=p['color'])
    
    draw.text((px + 20, py + 52), p['title'], font=font_pillar_title, fill='#0F172A')
    
    # wrap desc
    words = p['desc'].split()
    lines = []
    curr = ''
    for w in words:
        test = curr + (' ' if curr else '') + w
        if font_pillar_desc.getbbox(test)[2] > (pillar_w - 40):
            lines.append(curr)
            curr = w
        else:
            curr = test
    if curr: lines.append(curr)
    
    dy = py + 88
    for l in lines:
        draw.text((px + 20, dy), l, font=font_pillar_desc, fill='#64748B')
        dy += 27

# =========================================================================
# SAVE TO DISK
# =========================================================================
out_ws = r'C:\Subjects\MOBILE COMPUTING\Capstone Project\SyncSphere\system_architecture_diagram.png'
brain_dir = r'C:\Users\haris\.gemini\antigravity\brain\1f3f2ab6-6ec9-4e09-9082-c75b295a1a9d'
os.makedirs(brain_dir, exist_ok=True)
out_brain = os.path.join(brain_dir, 'system_architecture_diagram.png')

img.save(out_ws, 'PNG', quality=95)
img.save(out_brain, 'PNG', quality=95)

print('SYSTEM ARCHITECTURE DIAGRAM GENERATED SUCCESSFULLY!')
print('Saved to:', out_ws)
print('Saved to:', out_brain)
