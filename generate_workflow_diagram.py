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

font_header = get_font(50, bold=True)
font_sub = get_font(25, bold=False)
font_step_badge = get_font(18, bold=True)
font_card_title = get_font(28, bold=True)
font_card_sub = get_font(20, bold=True)
font_body = get_font(20, bold=False)
font_body_bold = get_font(20, bold=True)
font_footer_title = get_font(22, bold=True)
font_footer_desc = get_font(18, bold=False)
font_arrow = get_font(18, bold=True)

# 1. Header Banner
header_box = (80, 50, WIDTH - 80, 185)
draw.rounded_rectangle(header_box, radius=20, fill='#0F172A')

# Accent line in header
draw.rounded_rectangle((80, 50, 96, 185), radius=8, fill='#3B82F6')

# Header text
draw.text((120, 72), 'SyncSphere: Module 1 – Offline Data Management Workflow', font=font_header, fill='#FFFFFF')
draw.text((120, 134), 'Architecture: On-Device CRUD Operations, State Lifecycle Tracking, Room Persistence & Reactive Flow', font=font_sub, fill='#94A3B8')

# Tag badge on top right of header
badge_box = (WIDTH - 420, 85, WIDTH - 110, 145)
draw.rounded_rectangle(badge_box, radius=12, fill='#1E293B', outline='#3B82F6', width=2)
draw.text((WIDTH - 395, 100), 'OFFLINE-FIRST CORE', font=get_font(21, bold=True), fill='#60A5FA')

# 2. Five Step Cards
cards_data = [
    {
        'step': 'STEP 01',
        'title': 'User Interaction',
        'tech': 'Jetpack Compose UI',
        'color': '#4F46E5',
        'light_color': '#EEF2FF',
        'bullets': [
            'Inspector enters record details (Title, Category, Location).',
            'Chooses action: "Save as Draft" or "Submit Inspection".',
            'Zero network latency: Operates seamlessly in offline mode.',
            'Dispatches user event asynchronously to ViewModel.'
        ]
    },
    {
        'step': 'STEP 02',
        'title': 'State & Versioning',
        'tech': 'ViewModel & Logic',
        'color': '#0284C7',
        'light_color': '#F0F9FF',
        'bullets': [
            'Generates unique record ID (e.g., REC-1002).',
            'Assigns SyncStatus lifecycle state:',
            '  • DRAFT (Saved for local editing)',
            '  • PENDING_SYNC (Queued for sync)',
            'Initializes localVersion = 1 with timestamp metadata.'
        ]
    },
    {
        'step': 'STEP 03',
        'title': 'Repository Layer',
        'tech': 'InspectionRepository',
        'color': '#0D9488',
        'light_color': '#F0FDFA',
        'bullets': [
            'Acts as Single Source of Truth for all data access.',
            'Converts Domain Model into InspectionRecordEntity.',
            'Generates parallel audit entry in SyncLogEntity.',
            'Cleanly abstracts database logic from UI views.'
        ]
    },
    {
        'step': 'STEP 04',
        'title': 'Local Persistence',
        'tech': 'Room DB & SQLite',
        'color': '#16A34A',
        'light_color': '#F0FDF4',
        'bullets': [
            'InspectionRecordDao executes @Insert or @Update.',
            'Records written to on-device SQLite database storage.',
            'ACID transactions ensure zero corruption or lost edits.',
            'Immediate local persistence without server contact.'
        ]
    },
    {
        'step': 'STEP 05',
        'title': 'Reactive UI Updates',
        'tech': 'Kotlin Flow Pipeline',
        'color': '#D97706',
        'light_color': '#FFFBEB',
        'bullets': [
            'Room DB automatically emits updated Flow<List<Record>>.',
            'Compose UI observes changes and re-renders in real-time.',
            'Updated counters, list items, and status chips appear instantly.',
            'Queues record seamlessly for Module 2 background sync.'
        ]
    }
]

start_x = 80
card_w = 416
gap = 40
card_top = 225
card_h = 660

for i, c in enumerate(cards_data):
    cx = start_x + i * (card_w + gap)
    cy = card_top
    
    # Outer Card with subtle shadow / border
    draw.rounded_rectangle((cx + 4, cy + 4, cx + card_w + 4, cy + card_h + 4), radius=18, fill='#E2E8F0')
    draw.rounded_rectangle((cx, cy, cx + card_w, cy + card_h), radius=18, fill='#FFFFFF', outline='#CBD5E1', width=2)
    
    # Card Header strip
    draw.rounded_rectangle((cx, cy, cx + card_w, cy + 120), radius=18, fill=c['light_color'])
    draw.rectangle((cx, cy + 100, cx + card_w, cy + 120), fill=c['light_color']) # square bottom
    
    # Accent top border
    draw.rounded_rectangle((cx, cy, cx + card_w, cy + 8), radius=4, fill=c['color'])
    
    # Step Badge
    badge_w = 90
    draw.rounded_rectangle((cx + 20, cy + 22, cx + 20 + badge_w, cy + 50), radius=8, fill=c['color'])
    draw.text((cx + 28, cy + 26), c['step'], font=font_step_badge, fill='#FFFFFF')
    
    # Tech tag
    draw.text((cx + 125, cy + 26), c['tech'], font=get_font(17, bold=True), fill=c['color'])
    
    # Card Title
    draw.text((cx + 20, cy + 68), c['title'], font=font_card_title, fill='#0F172A')
    
    # Dividing line
    draw.line((cx + 20, cy + 135, cx + card_w - 20, cy + 135), fill='#E2E8F0', width=2)
    
    # Bullets
    text_y = cy + 160
    for bullet in c['bullets']:
        if bullet.strip().startswith('•'):
            draw.text((cx + 45, text_y), bullet.strip(), font=font_body, fill='#334155')
            text_y += 34
        else:
            # Bullet point circle
            draw.ellipse((cx + 24, text_y + 8, cx + 32, text_y + 16), fill=c['color'])
            # Word wrap bullet
            words = bullet.split()
            lines = []
            curr = ''
            for w in words:
                test_str = curr + (' ' if curr else '') + w
                bbox = font_body.getbbox(test_str)
                if bbox[2] - bbox[0] > (card_w - 65):
                    lines.append(curr)
                    curr = w
                else:
                    curr = test_str
            if curr:
                lines.append(curr)
                
            for line in lines:
                draw.text((cx + 42, text_y), line, font=font_body, fill='#334155')
                text_y += 32
            text_y += 14

# Connecting arrows between cards
for i in range(4):
    ax1 = start_x + (i + 1) * card_w + i * gap + 5
    ax2 = ax1 + gap - 10
    ay = card_top + 60
    
    # Arrow line
    draw.line((ax1, ay, ax2, ay), fill='#94A3B8', width=5)
    # Arrow head
    draw.polygon([(ax2 + 8, ay), (ax2 - 2, ay - 8), (ax2 - 2, ay + 8)], fill='#94A3B8')

# Return / Reactive Feedback Arrow (from Step 5 / Step 4 back to Step 1)
loop_y = 925
draw.line((start_x + 4 * (card_w + gap) + 208, card_top + card_h, start_x + 4 * (card_w + gap) + 208, loop_y), fill='#D97706', width=4)
draw.line((start_x + 4 * (card_w + gap) + 208, loop_y, start_x + 208, loop_y), fill='#D97706', width=4)
draw.line((start_x + 208, loop_y, start_x + 208, card_top + card_h + 8), fill='#D97706', width=4)
# Arrow head pointing back up to Step 1
draw.polygon([(start_x + 208, card_top + card_h), (start_x + 200, card_top + card_h + 12), (start_x + 216, card_top + card_h + 12)], fill='#D97706')

# Feedback loop label badge
loop_badge = (WIDTH // 2 - 300, loop_y - 20, WIDTH // 2 + 300, loop_y + 20)
draw.rounded_rectangle(loop_badge, radius=12, fill='#FFFBEB', outline='#D97706', width=2)
draw.text((WIDTH // 2 - 275, loop_y - 12), 'REACTIVE FEEDBACK: Room DB Emits Flow Stream Directly to Compose UI', font=font_step_badge, fill='#B45309')

# 3. Bottom Summary Pillars (4 cards)
pillar_top = 985
pillar_h = 285
pillar_w = (WIDTH - 160 - 3 * 30) // 4
pillars_data = [
    {
        'title': '1. Offline-First Autonomy',
        'desc': 'All CRUD operations execute directly against local SQLite storage. No server check or network lag ever blocks user inspection tasks.',
        'color': '#4F46E5'
    },
    {
        'title': '2. Room Database Engine',
        'desc': 'Android Jetpack Room serves as an ORM layer over SQLite, providing compile-time SQL verification and ACID transaction guarantees.',
        'color': '#0284C7'
    },
    {
        'title': '3. Sync Lifecycle Tracking',
        'desc': 'Granular SyncStatus states (DRAFT, PENDING_SYNC, SYNCED) isolate unfinished local drafts from inspection reports queued for sync.',
        'color': '#16A34A'
    },
    {
        'title': '4. Reactive Flow Streams',
        'desc': 'Kotlin Coroutines Flow broadcasts database updates instantly to UI screens, eliminating stale screens and manual pull-to-refresh.',
        'color': '#D97706'
    }
]

for j, p in enumerate(pillars_data):
    px = 80 + j * (pillar_w + 30)
    py = pillar_top
    draw.rounded_rectangle((px, py, px + pillar_w, py + pillar_h), radius=16, fill='#FFFFFF', outline='#E2E8F0', width=2)
    # top accent bar
    draw.rounded_rectangle((px, py, px + pillar_w, py + 8), radius=4, fill=p['color'])
    
    draw.text((px + 24, py + 26), p['title'], font=font_footer_title, fill='#0F172A')
    
    # wrap desc
    words = p['desc'].split()
    lines = []
    curr = ''
    for w in words:
        test_str = curr + (' ' if curr else '') + w
        bbox = font_footer_desc.getbbox(test_str)
        if bbox[2] - bbox[0] > (pillar_w - 48):
            lines.append(curr)
            curr = w
        else:
            curr = test_str
    if curr:
        lines.append(curr)
    
    desc_y = py + 75
    for line in lines:
        draw.text((px + 24, desc_y), line, font=font_footer_desc, fill='#64748B')
        desc_y += 30

# Save outputs
out_ws = r'C:\Subjects\MOBILE COMPUTING\Capstone Project\SyncSphere\module1_workflow_diagram.png'
brain_dir = r'C:\Users\haris\.gemini\antigravity\brain\1f3f2ab6-6ec9-4e09-9082-c75b295a1a9d'
os.makedirs(brain_dir, exist_ok=True)
out_brain = os.path.join(brain_dir, 'module1_workflow_diagram.png')

img.save(out_ws, 'PNG', quality=95)
img.save(out_brain, 'PNG', quality=95)

print('SUCCESS: Saved diagram to:')
print(out_ws)
print(out_brain)
