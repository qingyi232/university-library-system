# -*- coding: utf-8 -*-
"""
只重新画指定的 5 张图并替换到文档中：
- 图4-1 系统总体架构图（文字较少 -> 增加描述）
- 图5-1 用户登录流程图（文字较少 -> 增加步骤描述）
- 图5-3 图书归还流程图（字不清晰 -> 增大字体+加粗）
- 图5-4 图书续借流程图（文字较少 -> 增加步骤描述）
- 图5-5 逾期处理流程图（文字较少 -> 增加步骤描述）
其他图不动！
"""

from docx import Document
from docx.shared import Cm, Pt
from docx.oxml.ns import qn
import os, re

import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
IMG_DIR = os.path.join(BASE_DIR, 'thesis_images')
SRC_FILE = os.path.join(BASE_DIR, '江晓琴-2201010546(1).docx')

plt.rcParams['font.sans-serif'] = ['SimHei', 'Microsoft YaHei']
plt.rcParams['axes.unicode_minus'] = False


def draw_system_architecture_v2():
    """图4-1: 增加每层的详细说明文字"""
    fig, ax = plt.subplots(1, 1, figsize=(15, 10))
    ax.set_xlim(0, 15)
    ax.set_ylim(0, 10)
    ax.axis('off')
    ax.set_title('系统总体架构图', fontsize=24, fontweight='bold', pad=20)

    def box(x, y, w, h, text, fs=14, fc='white'):
        rect = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.1",
                              facecolor=fc, edgecolor='black', linewidth=2)
        ax.add_patch(rect)
        ax.text(x + w / 2, y + h / 2, text, ha='center', va='center',
                fontsize=fs, fontweight='bold', linespacing=1.3)

    def layer_label(y, text):
        ax.text(7.5, y, text, ha='center', fontsize=18, fontweight='bold',
                color='#333333')

    box(0.5, 8.8, 14, 0.9,
        '客户端层：Web浏览器（Chrome / Firefox / Edge / Safari）\n'
        '用户通过浏览器访问系统，支持PC端和移动端自适应', 14, '#F0F8FF')

    ax.annotate('', xy=(7.5, 8.8), xytext=(7.5, 8.4),
                arrowprops=dict(arrowstyle='->', color='#333', lw=2.5))
    layer_label(8.5, 'HTTP/HTTPS 请求')

    labels_front = [
        'Vue 3 框架\n组合式API\n响应式数据绑定',
        'Element Plus\nUI组件库\n提供丰富交互组件',
        'Pinia\n状态管理\n管理全局共享状态',
        'Vue Router\n路由管理\n页面导航与权限拦截',
        'Axios\nHTTP客户端\n请求拦截与响应处理'
    ]
    for i, lb in enumerate(labels_front):
        box(0.3 + i * 2.9, 6.4, 2.7, 1.6, lb, 11, '#E8F5E9')

    layer_label(8.15, '前端展示层（Vue 3 + Element Plus + Vite）')

    ax.annotate('', xy=(7.5, 6.4), xytext=(7.5, 5.95),
                arrowprops=dict(arrowstyle='->', color='#333', lw=2.5))
    box(5.5, 5.5, 4, 0.5, 'RESTful API 接口（JSON数据交互）', 13, '#FFF8E1')

    labels_back = [
        'Spring Security\n安全框架\n认证与授权管理\n过滤器链拦截',
        'Spring Boot 2.7\n后端核心框架\n自动配置与依赖注入\n内嵌Tomcat服务器',
        'MyBatis-Plus\nORM框架\n简化数据库CRUD\n自动分页与代码生成',
        'JWT令牌认证\n无状态身份验证\nToken生成与校验\n角色权限控制'
    ]
    for i, lb in enumerate(labels_back):
        box(0.5 + i * 3.6, 3.2, 3.3, 1.8, lb, 11, '#E3F2FD')

    layer_label(5.2, '后端服务层（Spring Boot + Spring Security + MyBatis-Plus）')

    ax.annotate('', xy=(7.5, 3.2), xytext=(7.5, 2.75),
                arrowprops=dict(arrowstyle='->', color='#333', lw=2.5))

    box(1, 1.0, 5.5, 1.4,
        'MySQL 8.0 关系型数据库\n存储用户、图书、借阅等核心业务数据\nInnoDB引擎，支持事务与索引优化', 12, '#FFF3E0')
    box(8, 1.0, 5.5, 1.4,
        'Redis 高性能缓存\n缓存热点数据与会话信息\n支持Token黑名单与验证码存储', 12, '#FFF3E0')

    layer_label(2.6, '数据存储层（MySQL 8.0 + Redis）')

    box(0.5, 0.0, 14, 0.7,
        '基础设施层：Windows/Linux + JDK 17 + Node.js 18 + Nginx反向代理 + Maven/npm构建工具', 13, '#F3E5F5')

    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'system_architecture.png')
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    print("  [1/5] system_architecture.png (v2) OK")
    return path


def draw_flow_v2(title, steps, filename, figsize=(13, None)):
    """改进版流程图：更大字体、更多文字、更清晰"""
    n = len(steps)
    gap = 2.0
    total_h = 2.0 + 1.8 + (n - 1) * gap + 2.0 + 1.5
    fw, fh = figsize
    if fh is None:
        fh = max(12, total_h * 0.85)
    fig, ax = plt.subplots(1, 1, figsize=(fw, fh))
    ax.set_xlim(0, fw)
    ax.set_ylim(0, total_h)
    ax.axis('off')
    ax.set_title(title, fontsize=24, fontweight='bold', pad=20)

    cx = fw / 2

    def oval(x, y, text):
        e = mpatches.Ellipse((x, y), 4.0, 1.0,
                             facecolor='#E8EAF6', edgecolor='black', linewidth=2)
        ax.add_patch(e)
        ax.text(x, y, text, ha='center', va='center', fontsize=17, fontweight='bold')

    def rect(x, y, text):
        lines = text.split('\n')
        h = 0.45 + len(lines) * 0.35
        r = FancyBboxPatch((x - 3.0, y - h / 2), 6.0, h,
                           boxstyle="round,pad=0.12",
                           facecolor='white', edgecolor='black', linewidth=2)
        ax.add_patch(r)
        ax.text(x, y, text, ha='center', va='center',
                fontsize=15, fontweight='bold', linespacing=1.4)

    def diamond(x, y, text):
        d = plt.Polygon([(x, y + 0.7), (x + 2.0, y), (x, y - 0.7), (x - 2.0, y)],
                        facecolor='#FFF9C4', edgecolor='black', linewidth=2)
        ax.add_patch(d)
        ax.text(x, y, text, ha='center', va='center', fontsize=14, fontweight='bold')

    def arrow(x1, y1, x2, y2):
        ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle='->', color='black', lw=2))

    start_y = total_h - 1.5
    oval(cx, start_y, '  开  始  ')

    for i, step in enumerate(steps):
        y = start_y - 1.8 - i * gap
        if i == 0:
            prev_bottom = start_y - 0.5
        else:
            prev_step = steps[i - 1]
            prev_y = start_y - 1.8 - (i - 1) * gap
            if prev_step.startswith('?'):
                prev_bottom = prev_y - 0.7
            else:
                lines_prev = prev_step.split('\n')
                h_prev = 0.45 + len(lines_prev) * 0.35
                prev_bottom = prev_y - h_prev / 2

        if step.startswith('?'):
            cur_top = y + 0.7
        else:
            lines_cur = step.split('\n')
            h_cur = 0.45 + len(lines_cur) * 0.35
            cur_top = y + h_cur / 2

        arrow(cx, prev_bottom, cx, cur_top)

        if step.startswith('?'):
            parts = step[1:].split('|')
            diamond(cx, y, parts[0])
            if len(parts) > 1:
                ax.text(cx + 2.5, y, parts[1], fontsize=14, fontweight='bold',
                        color='#D32F2F')
            if i < n - 1:
                ax.text(cx - 1.2, y - 0.95, '  是  ', fontsize=14,
                        fontweight='bold', color='#388E3C')
        else:
            rect(cx, y, step)

    last_y = start_y - 1.8 - (n - 1) * gap
    end_y = last_y - 2.0
    if steps[-1].startswith('?'):
        last_bottom = last_y - 0.7
    else:
        lines_last = steps[-1].split('\n')
        h_last = 0.45 + len(lines_last) * 0.35
        last_bottom = last_y - h_last / 2

    oval(cx, end_y, '  结  束  ')
    arrow(cx, last_bottom, cx, end_y + 0.5)

    plt.tight_layout()
    path = os.path.join(IMG_DIR, filename)
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    return path


def replace_specific_images(doc, targets):
    """Only replace specific figure images."""
    print("  替换指定图片...")
    replaced = 0
    paragraphs = doc.paragraphs

    for i, p in enumerate(paragraphs):
        text = p.text.strip()
        fig_key = None
        for key in targets:
            if text.startswith(key) and ('图' in text):
                fig_key = key
                break

        if fig_key is None:
            continue

        img_file, width = targets[fig_key]
        img_path = os.path.join(IMG_DIR, img_file)

        if not os.path.exists(img_path):
            print(f"    warning: {img_path} not found, skip")
            continue

        for j in range(max(0, i - 3), i):
            check_p = paragraphs[j]
            drawings = check_p._element.findall('.//' + qn('w:drawing'))
            if drawings:
                for d in drawings:
                    d.getparent().remove(d)
                run = check_p.add_run()
                run.add_picture(img_path, width=width)
                replaced += 1
                print(f"    replaced: {fig_key} ({img_file})")
                break

    print(f"  total replaced: {replaced}")
    return replaced


def main():
    print("=" * 60)
    print("  Fix specific images: 4-1, 5-1, 5-3, 5-4, 5-5")
    print("=" * 60)

    print("\nStep 1: Regenerate 5 images...")

    draw_system_architecture_v2()

    draw_flow_v2(
        '用户登录流程图',
        [
            '用户打开系统首页\n进入登录界面',
            '输入用户名和密码\n选择登录角色（管理员/教师/学生）',
            '?前端表单校验\n是否完整?|否 -> 提示必填项',
            '发送POST请求到\n/api/auth/login接口',
            '?后端验证用户名\n密码是否正确?|否 -> 返回错误提示',
            '?检查账号状态\n是否启用?|否 -> 提示账号已禁用',
            '生成JWT访问令牌\n存储到浏览器localStorage',
            '根据用户角色跳转\n管理员/教师->仪表板\n学生->图书馆门户'
        ],
        'login_flow.png'
    )
    print("  [2/5] login_flow.png (v2) OK")

    draw_flow_v2(
        '图书归还流程图',
        [
            '读者登录系统\n进入"我的借阅"页面',
            '查看当前借阅列表\n选择需要归还的图书',
            '点击"归还"按钮\n系统发起归还请求',
            '?系统检查是否逾期\n（当前日期>应还日期）?|是 -> 自动计算逾期罚金',
            '提交归还请求到后端\nPUT /api/borrows/{id}/return',
            '管理员在归还审核页面\n确认图书归还操作',
            '更新借阅记录状态\n设置status=RETURNED\n记录实际归还日期',
            '图书可借数量+1\n更新book表available_quantity'
        ],
        'return_flow.png'
    )
    print("  [3/5] return_flow.png (v2) OK")

    draw_flow_v2(
        '图书续借流程图',
        [
            '读者登录系统\n进入"我的借阅"页面',
            '查看当前借阅中的图书\n找到需要续借的记录',
            '点击"续借"按钮\n发起续借申请',
            '?检查是否已逾期\n（当前日期>应还日期）?|是 -> 提示不可续借\n需先归还',
            '?检查续借次数\n是否超过上限（1次）?|是 -> 提示已达续借上限',
            '后端处理续借请求\nPUT /api/borrows/{id}/renew',
            '延长应还日期15天\n更新due_date字段',
            '续借次数renew_count+1\n记录续借操作日志',
            '续借成功\n系统发送续借确认通知'
        ],
        'renew_flow.png'
    )
    print("  [4/5] renew_flow.png (v2) OK")

    draw_flow_v2(
        '逾期处理流程图',
        [
            '系统定时任务自动执行\n扫描所有status=BORROWED的记录',
            '?检查应还日期due_date\n是否早于当前日期?|否 -> 跳过该记录',
            '将借阅状态标记为OVERDUE\n更新borrow_record表状态字段',
            '计算逾期天数与罚金\n罚金 = 逾期天数 x 每日罚金标准',
            '发送逾期提醒通知\n告知读者逾期天数和罚金金额',
            '?读者是否归还图书\n并缴纳罚金?|否 -> 继续累计罚金\n限制借阅权限',
            '管理员确认罚金缴纳\n更新fine_paid状态',
            '恢复读者借阅权限\n允许继续借阅新图书'
        ],
        'overdue_flow.png'
    )
    print("  [5/5] overdue_flow.png (v2) OK")

    print("\nStep 2: Open document and replace images...")
    doc = Document(SRC_FILE)
    print(f"  paragraphs: {len(doc.paragraphs)}")

    targets = {
        '图4-1': ('system_architecture.png', Cm(14)),
        '图5-1': ('login_flow.png', Cm(11)),
        '图5-3': ('return_flow.png', Cm(11)),
        '图5-4': ('renew_flow.png', Cm(11)),
        '图5-5': ('overdue_flow.png', Cm(11)),
    }

    count = replace_specific_images(doc, targets)

    print("\nStep 3: Save document...")
    doc.save(SRC_FILE)
    size = os.path.getsize(SRC_FILE)
    print(f"  saved: {SRC_FILE}")
    print(f"  size: {size:,} bytes")

    print(f"\n{'=' * 60}")
    print(f"  Done! Replaced {count} images")
    print(f"  Only changed: 4-1, 5-1, 5-3, 5-4, 5-5")
    print(f"  Unchanged: 3-1, 3-2, 3-3, 4-2, 4-3, 5-2")
    print(f"{'=' * 60}")


if __name__ == '__main__':
    main()
