import os
from PIL import Image, ImageDraw, ImageFont

WIDTH = 2400
HEIGHT = 1350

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
font_footer_title = get_font(22, bold=True)
font_footer_desc = get_font(18, bold=False)
font_arrow = get_font(18, bold=True)

def generate_diagram(config, filename):
    img = Image.new('RGB', (WIDTH, HEIGHT), color='#F8FAFC')
    draw = ImageDraw.Draw(img)

    # 1. Header Banner
    header_box = (80, 50, WIDTH - 80, 185)
    draw.rounded_rectangle(header_box, radius=20, fill='#0F172A')
    draw.rounded_rectangle((80, 50, 96, 185), radius=8, fill=config['theme_color'])

    # Header text
    draw.text((120, 72), config['title'], font=font_header, fill='#FFFFFF')
    draw.text((120, 134), config['subtitle'], font=font_sub, fill='#94A3B8')

    # Tag badge on top right of header
    badge_w = 340
    badge_box = (WIDTH - 80 - badge_w - 20, 85, WIDTH - 100, 145)
    draw.rounded_rectangle(badge_box, radius=12, fill='#1E293B', outline=config['theme_color'], width=2)
    draw.text((WIDTH - 80 - badge_w, 100), config['tag'], font=get_font(20, bold=True), fill=config['tag_color'])

    # 2. Five Step Cards
    start_x = 80
    card_w = 416
    gap = 40
    card_top = 225
    card_h = 660

    for i, c in enumerate(config['cards']):
        cx = start_x + i * (card_w + gap)
        cy = card_top

        # Outer Card shadow & background
        draw.rounded_rectangle((cx + 4, cy + 4, cx + card_w + 4, cy + card_h + 4), radius=18, fill='#E2E8F0')
        draw.rounded_rectangle((cx, cy, cx + card_w, cy + card_h), radius=18, fill='#FFFFFF', outline='#CBD5E1', width=2)

        # Card Header strip
        draw.rounded_rectangle((cx, cy, cx + card_w, cy + 120), radius=18, fill=c['light_color'])
        draw.rectangle((cx, cy + 100, cx + card_w, cy + 120), fill=c['light_color'])

        # Accent top border
        draw.rounded_rectangle((cx, cy, cx + card_w, cy + 8), radius=4, fill=c['color'])

        # Step Badge
        draw.rounded_rectangle((cx + 20, cy + 22, cx + 110, cy + 50), radius=8, fill=c['color'])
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
                draw.ellipse((cx + 24, text_y + 8, cx + 32, text_y + 16), fill=c['color'])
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
        draw.line((ax1, ay, ax2, ay), fill='#94A3B8', width=5)
        draw.polygon([(ax2 + 8, ay), (ax2 - 2, ay - 8), (ax2 - 2, ay + 8)], fill='#94A3B8')

    # Return / Feedback Loop Arrow
    loop_y = 925
    draw.line((start_x + 4 * (card_w + gap) + 208, card_top + card_h, start_x + 4 * (card_w + gap) + 208, loop_y), fill=config['theme_color'], width=4)
    draw.line((start_x + 4 * (card_w + gap) + 208, loop_y, start_x + 208, loop_y), fill=config['theme_color'], width=4)
    draw.line((start_x + 208, loop_y, start_x + 208, card_top + card_h + 8), fill=config['theme_color'], width=4)
    draw.polygon([(start_x + 208, card_top + card_h), (start_x + 200, card_top + card_h + 12), (start_x + 216, card_top + card_h + 12)], fill=config['theme_color'])

    # Feedback loop badge
    lb_w = 680
    loop_badge = (WIDTH // 2 - lb_w // 2, loop_y - 20, WIDTH // 2 + lb_w // 2, loop_y + 20)
    draw.rounded_rectangle(loop_badge, radius=12, fill='#FFFBEB', outline=config['theme_color'], width=2)
    draw.text((WIDTH // 2 - lb_w // 2 + 25, loop_y - 12), config['loop_text'], font=font_step_badge, fill='#B45309')

    # 3. Bottom Summary Pillars (4 cards)
    pillar_top = 985
    pillar_h = 285
    pillar_w = (WIDTH - 160 - 3 * 30) // 4

    for j, p in enumerate(config['pillars']):
        px = 80 + j * (pillar_w + 30)
        py = pillar_top
        draw.rounded_rectangle((px, py, px + pillar_w, py + pillar_h), radius=16, fill='#FFFFFF', outline='#E2E8F0', width=2)
        draw.rounded_rectangle((px, py, px + pillar_w, py + 8), radius=4, fill=p['color'])

        draw.text((px + 24, py + 26), p['title'], font=font_footer_title, fill='#0F172A')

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

    # Save to workspace and brain directory
    out_ws = os.path.join(r'C:\Subjects\MOBILE COMPUTING\Capstone Project\SyncSphere', filename)
    brain_dir = r'C:\Users\haris\.gemini\antigravity\brain\1f3f2ab6-6ec9-4e09-9082-c75b295a1a9d'
    os.makedirs(brain_dir, exist_ok=True)
    out_brain = os.path.join(brain_dir, filename)

    img.save(out_ws, 'PNG', quality=95)
    img.save(out_brain, 'PNG', quality=95)
    print(f'Successfully generated {filename} at {out_ws} and {out_brain}')

# CONFIGURATION FOR MODULE 2
config_m2 = {
    'title': 'SyncSphere: Module 2 – Connectivity-Aware Synchronization Workflow',
    'subtitle': 'Network Monitoring, WorkManager Scheduling, REST API Sync & Resilience Mechanism',
    'tag': 'CONNECTIVITY & SYNC CORE',
    'theme_color': '#0284C7',
    'tag_color': '#38BDF8',
    'loop_text': 'RESILIENCE LOOP: Automatic Retry with Exponential Backoff on Connection Loss',
    'cards': [
        {
            'step': 'STEP 01',
            'title': 'Network Sensing',
            'tech': 'ConnectivityManager & Flow',
            'color': '#2563EB',
            'light_color': '#EFF6FF',
            'bullets': [
                'Monitors Wi-Fi and Cellular status via Android NetworkCallback.',
                'Emits real-time online/offline states using Kotlin callbackFlow.',
                'Zero battery drain: Purely event-driven OS notification.',
                'Alerts SyncManager immediately upon network reconnection.'
            ]
        },
        {
            'step': 'STEP 02',
            'title': 'Task Scheduling',
            'tech': 'SyncManager & Constraints',
            'color': '#0284C7',
            'light_color': '#F0F9FF',
            'bullets': [
                'Enforces NetworkType.CONNECTED execution constraint.',
                'Schedules one-time immediate sync or 15-min periodic job.',
                'Integrates with Android Doze mode for battery efficiency.',
                'Deduplicates tasks via ExistingWorkPolicy.KEEP.'
            ]
        },
        {
            'step': 'STEP 03',
            'title': 'Background Work',
            'tech': 'Android WorkManager',
            'color': '#0D9488',
            'light_color': '#F0FDFA',
            'bullets': [
                'SyncWorker executes asynchronously on Dispatchers.IO.',
                'Guarantees execution even if app is closed or killed.',
                'Queries Room DB for PENDING_SYNC or PENDING_DELETE records.',
                'Serializes inspection records into structured JSON payloads.'
            ]
        },
        {
            'step': 'STEP 04',
            'title': 'REST API Sync',
            'tech': 'Retrofit & OkHttp Service',
            'color': '#16A34A',
            'light_color': '#F0FDF4',
            'bullets': [
                'Transmits local additions & edits to POST /api/records/sync.',
                'Pulls remote updates from GET /api/records simultaneously.',
                'Performs bi-directional synchronization with Flask backend.',
                'Receives server confirmation IDs and version tags.'
            ]
        },
        {
            'step': 'STEP 05',
            'title': 'State Finalization',
            'tech': 'Backoff Policy & Logging',
            'color': '#D97706',
            'light_color': '#FFFBEB',
            'bullets': [
                'On success: Updates local record status to SYNCED.',
                'On failure: Retries with exponential backoff policy.',
                'Records remain safe in local SQLite without data loss.',
                'Writes status entry in SyncLogDao for monitoring.'
            ]
        }
    ],
    'pillars': [
        {
            'title': '1. Event-Driven Sensing',
            'desc': 'Android NetworkCallback detects Wi-Fi/cellular transitions instantly without polling battery drain.',
            'color': '#2563EB'
        },
        {
            'title': '2. Guaranteed Work Execution',
            'desc': 'WorkManager persists sync tasks across app exits, process death, and device reboots.',
            'color': '#0284C7'
        },
        {
            'title': '3. Bi-Directional Batch Sync',
            'desc': 'Sends local field inspections and pulls newer server modifications in a single optimized payload.',
            'color': '#16A34A'
        },
        {
            'title': '4. Fault-Tolerant Retry Loop',
            'desc': 'Exponential backoff gracefully handles spotty cellular networks, retrying when network stabilizes.',
            'color': '#D97706'
        }
    ]
}

# CONFIGURATION FOR MODULE 3
config_m3 = {
    'title': 'SyncSphere: Module 3 – Conflict Detection & Resolution Workflow',
    'subtitle': 'Distributed Version Tracking, Concurrency Detection, Automated Rules & Interactive Resolution',
    'tag': 'DATA INTEGRITY ENGINE',
    'theme_color': '#7C3AED',
    'tag_color': '#A78BFA',
    'loop_text': 'CONSENSUS LOOP: User Resolved Record Committed to Room DB & Re-synced to Server',
    'cards': [
        {
            'step': 'STEP 01',
            'title': 'Version Tracking',
            'tech': 'Dual-Version Metadata',
            'color': '#6366F1',
            'light_color': '#EEF2FF',
            'bullets': [
                'Maintains localVersion and serverVersion on each record.',
                'Attaches ISO timestamp (updatedAt) upon every field edit.',
                'Flask central database maintains master server_version.',
                'Establishes foundation for optimistic concurrency control.'
            ]
        },
        {
            'step': 'STEP 02',
            'title': 'Conflict Detection',
            'tech': 'Optimistic Concurrency',
            'color': '#E11D48',
            'light_color': '#FFF1F2',
            'bullets': [
                'SyncWorker passes base version to server during sync.',
                'Server compares incoming version against master version.',
                'If server_version > client_version, concurrent edit flagged.',
                'Server returns HTTP 409 Conflict with conflicting remote copy.'
            ]
        },
        {
            'step': 'STEP 03',
            'title': 'Rule Evaluation',
            'tech': 'Automated Rule Engine',
            'color': '#EA580C',
            'light_color': '#FFF7ED',
            'bullets': [
                'Evaluates field differences (Title, Location, Category).',
                'If edits are non-overlapping, performs auto three-way merge.',
                'Applies Last-Write-Wins (LWW) timestamp rule where safe.',
                'Escalates to manual resolution if conflicting core fields overlap.'
            ]
        },
        {
            'step': 'STEP 04',
            'title': 'Resolution Screen',
            'tech': 'ConflictResolutionScreen',
            'color': '#0284C7',
            'light_color': '#F0F9FF',
            'bullets': [
                'Record status set to CONFLICT; alert badge shown on UI.',
                'Side-by-side visual diff: Local Changes vs Server Copy.',
                'Highlights differences clearly to field inspector.',
                'Inspector chooses between Keep Local, Accept Server, or Merge.'
            ]
        },
        {
            'step': 'STEP 05',
            'title': 'Consensus Commit',
            'tech': 'Atomic Room & DB Commit',
            'color': '#16A34A',
            'light_color': '#F0FDF4',
            'bullets': [
                'Selected resolution applied to local Room database.',
                'Increments version counter to establish new consensus state.',
                'Status reset to SYNCED and changes pushed back to server.',
                'Creates audit entry in SyncLogEntity verifying decision.'
            ]
        }
    ],
    'pillars': [
        {
            'title': '1. Optimistic Concurrency',
            'desc': 'Version numbers catch concurrent multi-user modifications without needing restrictive database locks.',
            'color': '#6366F1'
        },
        {
            'title': '2. Automated Rule Engine',
            'desc': 'Automatically merges non-conflicting field updates and applies deterministic timestamp fallbacks.',
            'color': '#E11D48'
        },
        {
            'title': '3. Side-by-Side Visual Diff',
            'desc': 'Interactive UI lets inspectors view local edits and server data side-by-side before committing.',
            'color': '#0284C7'
        },
        {
            'title': '4. Lossless Resolution',
            'desc': 'Inspectors choose Keep Local, Accept Server, or Merge, preventing inadvertent field data overwrite.',
            'color': '#16A34A'
        }
    ]
}

# CONFIGURATION FOR MODULE 4
config_m4 = {
    'title': 'SyncSphere: Module 4 – Data Management & Sync Monitoring Workflow',
    'subtitle': 'Central Server Orchestration, Audit Trail Logging, Real-Time Analytics & Diagnostics',
    'tag': 'MONITORING & GOVERNANCE',
    'theme_color': '#0D9488',
    'tag_color': '#2DD4BF',
    'loop_text': 'TELEMETRY LOOP: Central Server Updates and Audit Logs Stream Live into Mobile UI',
    'cards': [
        {
            'step': 'STEP 01',
            'title': 'Central Server',
            'tech': 'Flask API & SQLite/MySQL',
            'color': '#1E293B',
            'light_color': '#F1F5F9',
            'bullets': [
                'Central Flask REST backend coordinates all mobile clients.',
                'Enforces JSON schema validation and data sanitization.',
                'Maintains master server_records table with ACID integrity.',
                'Tracks record versions and prevents multi-device collisions.'
            ]
        },
        {
            'step': 'STEP 02',
            'title': 'Audit Logging',
            'tech': 'SyncLogDao & Entity',
            'color': '#0284C7',
            'light_color': '#F0F9FF',
            'bullets': [
                'Logs every sync attempt directly in on-device SQLite.',
                'Captures action type, record title, status, and timestamp.',
                'Stores diagnostic messages (e.g. "Queued Offline", "Timeout").',
                'Provides tamper-evident local audit history of all data flow.'
            ]
        },
        {
            'step': 'STEP 03',
            'title': 'Sync Activity Feed',
            'tech': 'SyncActivityScreen',
            'color': '#0D9488',
            'light_color': '#F0FDFA',
            'bullets': [
                'Renders chronological timeline of synchronization activities.',
                'Color-coded badges: Synced (Green), Pending (Amber), Failed (Red).',
                'Includes search & filter chips for quick record audit.',
                'Offers one-tap manual "Force Sync" trigger for field users.'
            ]
        },
        {
            'step': 'STEP 04',
            'title': 'Dashboard Metrics',
            'tech': 'MetricCard Analytics',
            'color': '#7C3AED',
            'light_color': '#F5F3FF',
            'bullets': [
                'Aggregates key metrics: Total, Synced, Pending, Conflicts, Failed.',
                'Reactive counters update dynamically via Kotlin Flow.',
                'Visual progress indicators display sync health at a glance.',
                'Empowers supervisors with complete situational visibility.'
            ]
        },
        {
            'step': 'STEP 05',
            'title': 'Diagnostics & Setup',
            'tech': 'Preferences & Banners',
            'color': '#16A34A',
            'light_color': '#F0FDF4',
            'bullets': [
                'Live connectivity banner across all screens (Online vs Offline).',
                'Configurable backend URL and port via UrlPreferencesManager.',
                'Database reset & demo seeding tools for rapid verification.',
                'Diagnostic toasts alert users to network transitions in real-time.'
            ]
        }
    ],
    'pillars': [
        {
            'title': '1. Central Data Governance',
            'desc': 'Central Flask backend maintains master records, coordinates updates, and preserves ACID integrity.',
            'color': '#1E293B'
        },
        {
            'title': '2. Comprehensive Audit Trail',
            'desc': 'Granular local logging tracks every record creation, sync attempt, conflict, and recovery event.',
            'color': '#0284C7'
        },
        {
            'title': '3. Real-Time Dashboard Metrics',
            'desc': 'Visual metric cards provide immediate feedback on sync queue size, success rate, and error states.',
            'color': '#7C3AED'
        },
        {
            'title': '4. Adaptive Network Diagnostics',
            'desc': 'Dynamic status banners and customizable endpoint settings ensure smooth deployment in field tests.',
            'color': '#16A34A'
        }
    ]
}

generate_diagram(config_m2, 'module2_workflow_diagram.png')
generate_diagram(config_m3, 'module3_workflow_diagram.png')
generate_diagram(config_m4, 'module4_workflow_diagram.png')
print('ALL 3 DIAGRAMS GENERATED SUCCESSFULLY!')
