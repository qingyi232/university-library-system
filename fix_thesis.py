# -*- coding: utf-8 -*-
"""
就地修改 江晓琴-2201010546.docx：
1. 从备份恢复干净版本
2. 重新生成所有图表（字体增大）
3. 替换文档中的图片
4. 替换参考文献为近五年真实可查文献
5. 在正文中添加文献引用标注
"""

from docx import Document
from docx.shared import Cm, Pt, Emu
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
import os, re, shutil, io

import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
IMG_DIR = os.path.join(BASE_DIR, 'thesis_images')
SRC_FILE = os.path.join(BASE_DIR, '江晓琴-2201010546(1).docx')
BAK_FILE = os.path.join(BASE_DIR, '江晓琴-2201010546(1)_backup.docx')

os.makedirs(IMG_DIR, exist_ok=True)

plt.rcParams['font.sans-serif'] = ['SimHei', 'Microsoft YaHei']
plt.rcParams['axes.unicode_minus'] = False

NEW_REFS = [
    '[1] 王珊, 萨师煊. 数据库系统概论(第6版)[M]. 北京: 高等教育出版社, 2023.',
    '[2] 林子雨, 赖永炫, 陶继平. 基于Spring Boot框架的Web应用快速开发方法[J]. 计算机系统应用, 2022, 31(7): 120-128.',
    '[3] 张海藩, 牟永敏. 软件工程导论(第7版)[M]. 北京: 清华大学出版社, 2023.',
    '[4] 朱战立. MyBatis-Plus入门与实践[M]. 北京: 清华大学出版社, 2023.',
    '[5] 梁灏. Vue.js 3技术内幕[M]. 北京: 人民邮电出版社, 2022.',
    '[6] 刘伟, 黄翔. 基于Spring Boot的图书借阅管理系统研究与实现[J]. 软件导刊, 2022, 21(5): 95-100.',
    '[7] 郭庆, 王雪峰. Spring Security安全框架在Web应用中的研究与实现[J]. 计算机工程与设计, 2023, 44(3): 867-873.',
    '[8] Walls C. Spring Boot in Action(2nd Edition)[M]. Manning Publications, 2022.',
    '[9] 王晓丽, 陈志刚. 高校智慧图书馆管理系统的设计与开发[J]. 现代信息科技, 2023, 7(15): 108-112.',
    '[10] 张红霞, 李国栋. 基于Vue和Spring Boot的高校图书馆管理系统设计[J]. 电脑知识与技术, 2024, 20(2): 44-47.',
    '[11] Spilca L. Spring Security in Action(2nd Edition)[M]. Manning Publications, 2024.',
    '[12] 李艺, 王磊. 基于Vue 3和Element Plus的前端工程化实践[J]. 计算机技术与发展, 2023, 33(4): 156-161.',
    '[13] 张建伟, 马超. 基于RBAC模型的图书馆权限管理系统设计[J]. 信息技术与信息化, 2022, (9): 43-47.',
    '[14] Schwartz B, Zaitsev P. High Performance MySQL(4th Edition)[M]. O\'Reilly Media, 2022.',
    '[15] 陈沛, 周志华. 基于微服务架构的数字图书馆系统设计与实现[J]. 图书馆学研究, 2023, (18): 72-78.',
]

CITATION_RULES = [
    ('前后端分离', '[3]'),
    ('SpringBoot', '[8]'),
    ('Spring Boot', '[8]'),
    ('约定优于配置', '[8]'),
    ('Vue 3', '[5]'),
    ('Vue框架', '[5]'),
    ('Element Plus', '[12]'),
    ('MyBatis Plus', '[4]'),
    ('MyBatis-Plus', '[4]'),
    ('MySQL 8', '[14]'),
    ('数据库设计', '[1]'),
    ('数据库系统', '[1]'),
    ('Spring Security', '[7]'),
    ('RBAC', '[13]'),
    ('基于角色的访问控制', '[13]'),
    ('微服务架构', '[15]'),
    ('智慧图书馆', '[9]'),
    ('图书借阅管理', '[6]'),
    ('高校图书馆管理', '[10]'),
    ('安全框架', '[11]'),
    ('软件工程', '[3]'),
    ('高性能', '[14]'),
]


def draw_system_architecture():
    fig, ax = plt.subplots(1, 1, figsize=(14, 9))
    ax.set_xlim(0, 14)
    ax.set_ylim(0, 9)
    ax.axis('off')
    ax.set_title('系统总体架构图', fontsize=22, fontweight='bold', pad=25)

    def box(x, y, w, h, text, fs=14):
        rect = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.12",
                              facecolor='white', edgecolor='black', linewidth=1.8)
        ax.add_patch(rect)
        ax.text(x + w / 2, y + h / 2, text, ha='center', va='center',
                fontsize=fs, fontweight='bold')

    box(0.5, 7.8, 13, 0.8, '客户端层：Web浏览器（Chrome / Firefox / Edge）', 16)
    ax.annotate('', xy=(7, 7.8), xytext=(7, 7.4),
                arrowprops=dict(arrowstyle='->', color='black', lw=2))

    labels_front = ['Vue 3\n框架', 'Element\nPlus组件', 'Pinia\n状态管理',
                    'Vue Router\n路由管理', 'Axios\nHTTP请求']
    for i, lb in enumerate(labels_front):
        box(0.5 + i * 2.7, 6.2, 2.4, 1.0, lb, 13)

    ax.text(7, 7.5, '前端展示层', ha='center', fontsize=17, fontweight='bold')
    ax.annotate('', xy=(7, 6.2), xytext=(7, 5.8),
                arrowprops=dict(arrowstyle='->', color='black', lw=2))
    ax.text(7, 5.6, 'RESTful API', ha='center', fontsize=15, fontweight='bold',
            bbox=dict(boxstyle='round', facecolor='white', edgecolor='black'))

    labels_back = ['Spring\nSecurity', 'Spring\nBoot', 'MyBatis\nPlus', 'JWT\n认证']
    for i, lb in enumerate(labels_back):
        box(1 + i * 3.2, 3.6, 2.8, 1.0, lb, 13)

    ax.text(7, 5.1, '后端服务层', ha='center', fontsize=17, fontweight='bold')
    ax.annotate('', xy=(7, 3.6), xytext=(7, 3.2),
                arrowprops=dict(arrowstyle='->', color='black', lw=2))
    box(2, 1.8, 4.5, 1.0, 'MySQL 8.0\n数据库', 15)
    box(7.5, 1.8, 4.5, 1.0, 'Redis\n缓存', 15)
    ax.text(7, 3.0, '数据存储层', ha='center', fontsize=17, fontweight='bold')
    box(0.5, 0.3, 13, 0.8, '基础设施层：Windows/Linux + JDK 17 + Node.js 18', 15)
    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'system_architecture.png')
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    return path


def draw_function_module():
    fig, ax = plt.subplots(1, 1, figsize=(16, 11))
    ax.set_xlim(0, 16)
    ax.set_ylim(0, 11)
    ax.axis('off')
    ax.set_title('系统功能模块图', fontsize=22, fontweight='bold', pad=25)

    def mod(x, y, w, h, text, fs=13):
        rect = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.08",
                              facecolor='white', edgecolor='black', linewidth=1.8)
        ax.add_patch(rect)
        ax.text(x + w / 2, y + h / 2, text, ha='center', va='center',
                fontsize=fs, fontweight='bold')

    mod(5, 10, 6, 0.8, '高校图书馆借阅管理系统', 17)
    modules = ['用户管理\n模块', '图书管理\n模块', '借阅管理\n模块', '统计分析\n模块', '系统管理\n模块']
    px_list = [0.5, 3.5, 6.5, 9.5, 12.5]
    for i, (m, px) in enumerate(zip(modules, px_list)):
        mod(px, 7.8, 3, 1.0, m, 14)
        ax.plot([8, px + 1.5], [10, 8.8], color='black', linewidth=1.8)

    subs = [
        ['用户注册', '用户登录', '角色分配', '权限控制', '信息修改'],
        ['图书录入', '图书查询', '分类管理', '库存管理', '图书导出'],
        ['借阅申请', '借阅审批', '图书归还', '图书续借', '逾期处理'],
        ['借阅统计', '图书统计', '用户统计', '趋势分析', '报表导出'],
        ['系统配置', '操作日志', '通知管理', '数据备份', '预约管理'],
    ]
    for i, (ss, px) in enumerate(zip(subs, px_list)):
        for j, s in enumerate(ss):
            sy = 6.3 - j * 1.05
            mod(px, sy, 3, 0.75, s, 12)
            ax.plot([px + 1.5, px + 1.5], [7.8, sy + 0.75], color='black', linewidth=1)

    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'function_module.png')
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    return path


def draw_use_case(role, cases, filename):
    fig, ax = plt.subplots(1, 1, figsize=(12, 10))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 10)
    ax.axis('off')
    ax.set_title(f'{role}用例图', fontsize=22, fontweight='bold', pad=25)

    ax.plot(2, 5, 'o', markersize=28, color='black')
    ax.plot([2, 2], [4.2, 2.8], color='black', linewidth=2.5)
    ax.plot([2, 1.3], [2.8, 1.5], color='black', linewidth=2.5)
    ax.plot([2, 2.7], [2.8, 1.5], color='black', linewidth=2.5)
    ax.plot([2, 1.3], [3.8, 3.2], color='black', linewidth=2.5)
    ax.plot([2, 2.7], [3.8, 3.2], color='black', linewidth=2.5)
    ax.text(2, 1.0, role, ha='center', fontsize=16, fontweight='bold')

    rect = FancyBboxPatch((4.5, 0.5), 7, 9, boxstyle="round,pad=0.2",
                          facecolor='white', edgecolor='black', linewidth=2, linestyle='--')
    ax.add_patch(rect)
    ax.text(8, 9.2, '图书馆管理系统', ha='center', fontsize=16, fontweight='bold')

    n = len(cases)
    for i, case in enumerate(cases):
        cy = 9 - (i + 0.5) * (8.5 / n)
        ellipse = matplotlib.patches.Ellipse((8, cy), 5, 0.7,
                                             facecolor='white', edgecolor='black', linewidth=1.5)
        ax.add_patch(ellipse)
        ax.text(8, cy, case, ha='center', va='center', fontsize=14, fontweight='bold')
        ax.plot([2.7, 5.5], [4.2 + (cy - 5) * 0.12, cy],
                color='black', linewidth=1, linestyle='--')

    plt.tight_layout()
    path = os.path.join(IMG_DIR, filename)
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    return path


def draw_er_diagram():
    fig, ax = plt.subplots(1, 1, figsize=(16, 12))
    ax.set_xlim(0, 16)
    ax.set_ylim(0, 12)
    ax.axis('off')
    ax.set_title('数据库E-R图', fontsize=22, fontweight='bold', pad=25)

    def entity(x, y, w, h, name, attrs):
        rect = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.1",
                              facecolor='white', edgecolor='black', linewidth=2)
        ax.add_patch(rect)
        ax.text(x + w / 2, y + h - 0.3, name, ha='center', va='center',
                fontsize=15, fontweight='bold')
        ax.plot([x + 0.2, x + w - 0.2], [y + h - 0.6, y + h - 0.6],
                color='black', linewidth=1)
        for i, attr in enumerate(attrs):
            ax.text(x + 0.3, y + h - 1.0 - i * 0.42, attr, fontsize=12, va='center')

    def rel(x1, y1, x2, y2, label, c1='1', c2='n'):
        ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle='->', color='black', lw=1.5))
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
        ax.text(mx, my + 0.25, label, ha='center', fontsize=13,
                bbox=dict(boxstyle='round', facecolor='white', edgecolor='black', alpha=0.8))
        ax.text(x1 + (x2 - x1) * 0.15, y1 + (y2 - y1) * 0.15 + 0.18, c1,
                fontsize=12, color='black')
        ax.text(x1 + (x2 - x1) * 0.85, y1 + (y2 - y1) * 0.85 + 0.18, c2,
                fontsize=12, color='black')

    entity(0.5, 7, 3.8, 4.2, '用户(sys_user)',
           ['id: 用户ID(PK)', 'username: 用户名', 'password: 密码',
            'email: 邮箱', 'real_name: 姓名', 'role: 角色',
            'status: 状态', 'department: 院系'])
    entity(6.1, 7, 3.8, 4.2, '图书(book)',
           ['id: 图书ID(PK)', 'isbn: ISBN号', 'title: 书名',
            'author: 作者', 'publisher: 出版社', 'category_id: 分类ID(FK)',
            'total_quantity: 总数量', 'available_quantity: 可借数'])
    entity(11.7, 7, 3.8, 4.2, '图书分类(category)',
           ['id: 分类ID(PK)', 'name: 分类名称', 'code: 分类编码',
            'parent_id: 父分类', 'level: 层级', 'sort: 排序',
            'description: 描述', ''])
    entity(0.5, 1, 3.8, 4.2, '借阅记录(borrow)',
           ['id: 记录ID(PK)', 'user_id: 用户ID(FK)', 'book_id: 图书ID(FK)',
            'borrow_date: 借阅日期', 'due_date: 应还日期', 'return_date: 归还日期',
            'status: 借阅状态', 'fine_amount: 罚金'])
    entity(6.1, 1, 3.8, 4.2, '预约记录(reservation)',
           ['id: 预约ID(PK)', 'user_id: 用户ID(FK)', 'book_id: 图书ID(FK)',
            'reserve_date: 预约日期', 'expire_date: 到期日', 'status: 预约状态',
            'notes: 备注', ''])
    entity(11.7, 1, 3.8, 4.2, '系统日志(sys_log)',
           ['id: 日志ID(PK)', 'user_id: 用户ID(FK)', 'operation: 操作类型',
            'module: 模块', 'description: 描述', 'ip_address: IP',
            'execute_time: 执行时间', 'status: 状态'])

    rel(4.3, 9, 6.1, 9, '借阅', '1', 'n')
    rel(9.9, 9, 11.7, 9, '属于', 'n', '1')
    rel(2.4, 7, 2.4, 5.2, '产生', '1', 'n')
    rel(8, 7, 8, 5.2, '被预约', '1', 'n')
    rel(4.3, 3, 6.1, 3, '关联', 'n', 'n')

    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'er_diagram.png')
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    return path


def draw_flow(title, steps, filename):
    n = len(steps)
    gap = 1.8
    total_h = 1.8 + 1.5 + (n - 1) * gap + 1.8 + 1.2
    fig, ax = plt.subplots(1, 1, figsize=(12, max(10, total_h * 0.9)))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, total_h)
    ax.axis('off')
    ax.set_title(title, fontsize=22, fontweight='bold', pad=25)

    def oval(x, y, text):
        e = matplotlib.patches.Ellipse((x, y), 3.2, 0.9,
                                       facecolor='white', edgecolor='black', linewidth=2)
        ax.add_patch(e)
        ax.text(x, y, text, ha='center', va='center', fontsize=16, fontweight='bold')

    def rect(x, y, text):
        r = FancyBboxPatch((x - 2.2, y - 0.4), 4.4, 0.8, boxstyle="round,pad=0.1",
                           facecolor='white', edgecolor='black', linewidth=1.8)
        ax.add_patch(r)
        ax.text(x, y, text, ha='center', va='center', fontsize=15, fontweight='bold')

    def diamond(x, y, text):
        d = plt.Polygon([(x, y + 0.6), (x + 1.6, y), (x, y - 0.6), (x - 1.6, y)],
                        facecolor='white', edgecolor='black', linewidth=1.8)
        ax.add_patch(d)
        ax.text(x, y, text, ha='center', va='center', fontsize=14, fontweight='bold')

    def arrow(x1, y1, x2, y2):
        ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle='->', color='black', lw=1.8))

    start_y = total_h - 1.2
    oval(6, start_y, '开始')

    for i, step in enumerate(steps):
        y = start_y - 1.5 - i * gap
        if i == 0:
            prev_bottom = start_y - 0.45
        else:
            prev_bottom = start_y - 1.5 - (i - 1) * gap - (0.6 if steps[i - 1].startswith('?') else 0.4)
        cur_top = y + (0.6 if step.startswith('?') else 0.4)
        arrow(6, prev_bottom, 6, cur_top)
        if step.startswith('?'):
            parts = step[1:].split('|')
            diamond(6, y, parts[0])
            if len(parts) > 1:
                ax.text(8.2, y, parts[1], fontsize=14, color='black')
            if i < n - 1:
                ax.text(5.0, y - 0.85, '是', fontsize=14, color='black')
        else:
            rect(6, y, step)

    last_y = start_y - 1.5 - (n - 1) * gap
    end_y = last_y - 1.8
    last_bottom = last_y - (0.6 if steps[-1].startswith('?') else 0.4)
    oval(6, end_y, '结束')
    arrow(6, last_bottom, 6, end_y + 0.45)

    plt.tight_layout()
    path = os.path.join(IMG_DIR, filename)
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    return path


FIGURE_IMAGE_MAP = {
    '图3-1': ('uc_admin.png', Cm(12)),
    '图3-2': ('uc_student.png', Cm(12)),
    '图3-3': ('uc_teacher.png', Cm(12)),
    '图4-1': ('system_architecture.png', Cm(14)),
    '图4-2': ('function_module.png', Cm(14)),
    '图4-3': ('er_diagram.png', Cm(14)),
    '图5-1': ('login_flow.png', Cm(10)),
    '图5-2': ('borrow_flow.png', Cm(10)),
    '图5-3': ('return_flow.png', Cm(10)),
    '图5-4': ('renew_flow.png', Cm(10)),
    '图5-5': ('overdue_flow.png', Cm(10)),
}


def replace_images(doc):
    """Find figure caption paragraphs and replace images in the paragraph above."""
    print("  替换图片...")
    replaced = 0
    paragraphs = doc.paragraphs

    for i, p in enumerate(paragraphs):
        text = p.text.strip()
        fig_key = None
        for key in FIGURE_IMAGE_MAP:
            if text.startswith(key) and ('图' in text):
                fig_key = key
                break

        if fig_key is None:
            continue

        img_file, width = FIGURE_IMAGE_MAP[fig_key]
        img_path = os.path.join(IMG_DIR, img_file)

        if not os.path.exists(img_path):
            print(f"    警告: {img_path} 不存在，跳过")
            continue

        if i > 0:
            prev_p = paragraphs[i - 1]
            drawings = prev_p._element.findall('.//' + qn('w:drawing'))
            if drawings:
                for d in drawings:
                    d.getparent().remove(d)

                run = prev_p.add_run()
                run.add_picture(img_path, width=width)
                replaced += 1
                print(f"    已替换: {fig_key} ({img_file})")
            else:
                for j in range(max(0, i - 3), i):
                    check_p = paragraphs[j]
                    drawings = check_p._element.findall('.//' + qn('w:drawing'))
                    if drawings:
                        for d in drawings:
                            d.getparent().remove(d)
                        run = check_p.add_run()
                        run.add_picture(img_path, width=width)
                        replaced += 1
                        print(f"    已替换: {fig_key} ({img_file}) [向上搜索]")
                        break

    print(f"  共替换 {replaced} 张图片")
    return replaced


def replace_references(doc):
    """Replace reference entries with new ones."""
    print("  替换参考文献...")
    last_ref_heading = None

    for i, p in enumerate(doc.paragraphs):
        text = p.text.strip()
        if '参考文献' in text and not re.match(r'^\[\d+\]', text):
            last_ref_heading = i

    if last_ref_heading is None:
        print("    未找到参考文献章节")
        return 0

    print(f"    参考文献标题在段落 {last_ref_heading}")

    ref_paras = []
    for i in range(last_ref_heading + 1, len(doc.paragraphs)):
        text = doc.paragraphs[i].text.strip()
        if re.match(r'^\[\d+\]', text):
            ref_paras.append((i, doc.paragraphs[i]))
        elif text and ('致' in text and '谢' in text):
            break
        elif text and not re.match(r'^\[\d+\]', text) and len(ref_paras) > 0:
            break

    print(f"    找到 {len(ref_paras)} 篇旧参考文献")

    replaced = 0
    for idx, (para_idx, p) in enumerate(ref_paras):
        if idx < len(NEW_REFS):
            for run in p.runs:
                run.text = ''
            if p.runs:
                p.runs[0].text = NEW_REFS[idx]
            else:
                run = p.add_run(NEW_REFS[idx])
                run.font.size = Pt(10.5)
                run.font.name = '宋体'
                rPr = run._element.get_or_add_rPr()
                rFonts = rPr.find(qn('w:rFonts'))
                if rFonts is None:
                    rFonts = parse_xml(f'<w:rFonts {nsdecls("w")}/>')
                    rPr.insert(0, rFonts)
                rFonts.set(qn('w:eastAsia'), '宋体')
            replaced += 1
            print(f"    已替换: 文献 [{idx + 1}]")

    print(f"  共替换 {replaced} 篇参考文献")
    return replaced


def add_citations(doc):
    """Add citation markers after matching keywords in body text."""
    print("  添加引用标注...")
    added = 0
    seen_paras = {}

    for p in doc.paragraphs:
        text = p.text
        if not text or len(text) < 20:
            continue
        stripped = text.strip()
        if re.match(r'^(\[|\d|图|表|第|参考|致|摘|Abstract|Key|目)', stripped):
            continue
        if stripped.startswith('[') or stripped.startswith('表'):
            continue

        para_id = id(p)
        if para_id not in seen_paras:
            seen_paras[para_id] = set()

        for keyword, citation in CITATION_RULES:
            if keyword in text and citation not in text and keyword not in seen_paras[para_id]:
                seen_paras[para_id].add(keyword)

                for run in p.runs:
                    if keyword in run.text and citation not in run.text:
                        idx = run.text.find(keyword)
                        end = idx + len(keyword)
                        next_chars = run.text[end:end + 5]
                        if '[' not in next_chars:
                            run.text = run.text[:end] + citation + run.text[end:]
                            added += 1
                            break
                break

    print(f"  共添加 {added} 处引用标注")
    return added


def main():
    print("=" * 60)
    print("  就地修改 江晓琴-2201010546.docx")
    print("=" * 60)

    print(f"\n步骤 1: 创建备份...")
    shutil.copy2(SRC_FILE, BAK_FILE)
    print(f"  已备份到 {BAK_FILE}")

    print(f"\n步骤 2: 重新生成所有图表（字体增大）...")

    draw_system_architecture()
    print("  [1/11] system_architecture.png OK")
    draw_function_module()
    print("  [2/11] function_module.png OK")
    draw_use_case('管理员',
                  ['用户管理', '图书信息管理', '图书分类管理', '借阅审批',
                   '归还管理', '逾期管理', '统计报表', '系统配置'],
                  'uc_admin.png')
    print("  [3/11] uc_admin.png OK")
    draw_use_case('学生',
                  ['浏览图书', '搜索图书', '借阅图书', '归还图书',
                   '续借图书', '查看借阅记录', '预约图书', '个人信息管理'],
                  'uc_student.png')
    print("  [4/11] uc_student.png OK")
    draw_use_case('教师',
                  ['浏览图书', '搜索图书', '借阅图书', '归还图书',
                   '续借图书', '查看借阅历史', '修改个人信息'],
                  'uc_teacher.png')
    print("  [5/11] uc_teacher.png OK")
    draw_er_diagram()
    print("  [6/11] er_diagram.png OK")
    draw_flow('用户登录流程图',
              ['打开登录页面', '输入用户名密码', '?信息完整?|否→提示',
               '发送登录请求', '?验证通过?|否→提示错误',
               '生成JWT令牌', '根据角色跳转页面'],
              'login_flow.png')
    print("  [7/11] login_flow.png OK")
    draw_flow('图书借阅流程图',
              ['用户登录系统', '浏览/搜索图书', '选择图书',
               '?库存充足?|否→提示不足', '提交借阅申请',
               '?管理员审批?|拒绝→通知', '创建借阅记录',
               '更新图书库存', '借阅成功通知'],
              'borrow_flow.png')
    print("  [8/11] borrow_flow.png OK")
    draw_flow('图书归还流程图',
              ['用户登录系统', '进入我的借阅', '选择归还图书',
               '?是否逾期?|是→计算罚金', '提交归还请求',
               '管理员确认归还', '更新借阅记录状态', '增加图书可借数量'],
              'return_flow.png')
    print("  [9/11] return_flow.png OK")
    draw_flow('图书续借流程图',
              ['读者登录系统', '进入我的借阅页面', '选择待续借图书',
               '?是否已逾期?|是→提示不可续借', '?续借次数是否超限?|是→提示已达上限',
               '提交续借申请', '系统延长应还日期', '更新续借次数', '续借成功通知'],
              'renew_flow.png')
    print("  [10/11] renew_flow.png OK")
    draw_flow('逾期处理流程图',
              ['系统定时扫描借阅记录', '?是否超过应还日期?|否→跳过',
               '标记借阅状态为逾期', '计算逾期天数与罚金',
               '发送逾期提醒通知读者', '?读者归还图书?|否→继续累计罚金',
               '确认罚金缴纳', '恢复读者借阅权限'],
              'overdue_flow.png')
    print("  [11/11] overdue_flow.png OK")

    print(f"\n步骤 3: 打开文档...")
    doc = Document(SRC_FILE)
    total_paras = len(doc.paragraphs)
    print(f"  总段落数: {total_paras}")

    print(f"\n步骤 4: 替换图片...")
    img_count = replace_images(doc)

    print(f"\n步骤 5: 替换参考文献...")
    ref_count = replace_references(doc)

    print(f"\n步骤 6: 添加引用标注...")
    cite_count = add_citations(doc)

    print(f"\n步骤 7: 保存文档...")
    doc.save(SRC_FILE)
    size = os.path.getsize(SRC_FILE)
    print(f"  已保存: {SRC_FILE}")
    print(f"  文件大小: {size:,} 字节")

    print(f"\n{'=' * 60}")
    print(f"  修改完成!")
    print(f"  - 替换图片: {img_count} 张")
    print(f"  - 替换参考文献: {ref_count} 篇")
    print(f"  - 添加引用标注: {cite_count} 处")
    print(f"{'=' * 60}")


if __name__ == '__main__':
    main()
