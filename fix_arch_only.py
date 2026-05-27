# -*- coding: utf-8 -*-
"""Only redraw and replace 图4-1 (system architecture diagram)"""

from docx import Document
from docx.shared import Cm
from docx.oxml.ns import qn
import os

import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
IMG_DIR = os.path.join(BASE_DIR, 'thesis_images')
SRC_FILE = os.path.join(BASE_DIR, '江晓琴-2201010546(1).docx')

plt.rcParams['font.sans-serif'] = ['SimHei', 'Microsoft YaHei']
plt.rcParams['axes.unicode_minus'] = False


def draw_arch():
    W, H = 16, 12
    fig, ax = plt.subplots(figsize=(W, H))
    ax.set_xlim(0, W)
    ax.set_ylim(0, H)
    ax.axis('off')

    def draw_box(x, y, w, h, text, fs=14, bg='white', lw=2):
        r = FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.15",
                           facecolor=bg, edgecolor='black', linewidth=lw)
        ax.add_patch(r)
        ax.text(x + w / 2, y + h / 2, text, ha='center', va='center',
                fontsize=fs, fontweight='bold', linespacing=1.4)

    def draw_arrow(x1, y1, x2, y2):
        ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle='->', lw=2.5, color='black'))

    def draw_label(x, y, text, fs=18):
        ax.text(x, y, text, ha='center', va='center',
                fontsize=fs, fontweight='bold', color='#222222')

    cx = W / 2
    margin = 0.8

    # Layer 1: client layer (top)
    L1_Y = 10.3
    L1_H = 0.9
    draw_box(margin, L1_Y, W - 2 * margin, L1_H,
             '客户端层：用户通过Web浏览器（Chrome / Firefox / Edge）访问系统', 16, '#EDE7F6')

    # Arrow from L1 down to L2 label
    L2_LABEL_Y = 9.8
    draw_arrow(cx, L1_Y, cx, L2_LABEL_Y)
    draw_label(cx, L2_LABEL_Y - 0.2, '前端展示层', 17)

    # Layer 2: frontend components
    L2_Y = 7.8
    L2_H = 1.5
    front_items = [
        ('Vue 3 框架\n组合式API\n响应式数据绑定', '#E8F5E9'),
        ('Element Plus\nUI组件库\n丰富的交互组件', '#E8F5E9'),
        ('Pinia\n全局状态管理\n用户信息/配置', '#E8F5E9'),
        ('Vue Router\n路由与导航守卫\n权限路由拦截', '#E8F5E9'),
        ('Axios\nHTTP请求封装\n拦截器/错误处理', '#E8F5E9'),
    ]
    box_w = (W - 2 * margin - 0.4 * 4) / 5
    for i, (txt, bg) in enumerate(front_items):
        bx = margin + i * (box_w + 0.4)
        draw_box(bx, L2_Y, box_w, L2_H, txt, 12, bg)

    # Arrow from L2 down
    API_Y = 7.1
    draw_arrow(cx, L2_Y, cx, API_Y + 0.35)
    draw_box(cx - 3.5, API_Y, 7, 0.5,
             'RESTful API 接口通信（JSON格式）', 15, '#FFF9C4')

    # Arrow from API down to L3 label
    L3_LABEL_Y = 6.5
    draw_arrow(cx, API_Y, cx, L3_LABEL_Y)
    draw_label(cx, L3_LABEL_Y - 0.2, '后端服务层', 17)

    # Layer 3: backend components
    L3_Y = 4.2
    L3_H = 1.7
    back_items = [
        ('Spring Security\n安全认证框架\n过滤器链拦截\n权限校验', '#E3F2FD'),
        ('Spring Boot 2.7\n核心后端框架\n自动配置\n内嵌Tomcat', '#E3F2FD'),
        ('MyBatis-Plus\nORM持久层框架\n通用CRUD\n分页插件', '#E3F2FD'),
        ('JWT 令牌认证\n无状态身份验证\nToken生成校验\n角色权限控制', '#E3F2FD'),
    ]
    box_w3 = (W - 2 * margin - 0.5 * 3) / 4
    for i, (txt, bg) in enumerate(back_items):
        bx = margin + i * (box_w3 + 0.5)
        draw_box(bx, L3_Y, box_w3, L3_H, txt, 12, bg)

    # Arrow from L3 down
    L4_LABEL_Y = 3.6
    draw_arrow(cx, L3_Y, cx, L4_LABEL_Y)
    draw_label(cx, L4_LABEL_Y - 0.2, '数据存储层', 17)

    # Layer 4: data storage
    L4_Y = 1.6
    L4_H = 1.3
    db_w = (W - 2 * margin - 1.0) / 2
    draw_box(margin, L4_Y, db_w, L4_H,
             'MySQL 8.0 关系型数据库\n存储用户/图书/借阅等核心数据\nInnoDB引擎 支持事务', 13, '#FFF3E0')
    draw_box(margin + db_w + 1.0, L4_Y, db_w, L4_H,
             'Redis 高性能缓存\n缓存会话/热点数据\nToken黑名单/验证码', 13, '#FFF3E0')

    # Layer 5: infrastructure (bottom)
    L5_Y = 0.3
    L5_H = 0.8
    draw_box(margin, L5_Y, W - 2 * margin, L5_H,
             '基础设施层：Windows / Linux + JDK 17 + Node.js 18 + Nginx + Maven', 15, '#F3E5F5')

    # Arrow from L4 down to L5
    draw_arrow(cx, L4_Y, cx, L5_Y + L5_H)

    ax.set_title('系统总体架构图', fontsize=26, fontweight='bold', y=0.98)
    plt.tight_layout(pad=1.0)
    path = os.path.join(IMG_DIR, 'system_architecture.png')
    plt.savefig(path, dpi=300, bbox_inches='tight', facecolor='white')
    plt.close()
    print("  system_architecture.png OK")
    return path


def replace_one_image(doc, fig_key, img_file, width):
    paragraphs = doc.paragraphs
    for i, p in enumerate(paragraphs):
        text = p.text.strip()
        if text.startswith(fig_key):
            img_path = os.path.join(IMG_DIR, img_file)
            for j in range(max(0, i - 3), i):
                check_p = paragraphs[j]
                drawings = check_p._element.findall('.//' + qn('w:drawing'))
                if drawings:
                    for d in drawings:
                        d.getparent().remove(d)
                    run = check_p.add_run()
                    run.add_picture(img_path, width=width)
                    print(f"  replaced: {fig_key}")
                    return True
    print(f"  NOT FOUND: {fig_key}")
    return False


def main():
    print("=" * 50)
    print("  Fix only: 4-1 system architecture")
    print("=" * 50)

    print("\n1. Redraw...")
    draw_arch()

    print("\n2. Replace in docx...")
    doc = Document(SRC_FILE)
    replace_one_image(doc, '图4-1', 'system_architecture.png', Cm(14))

    print("\n3. Save...")
    doc.save(SRC_FILE)
    size = os.path.getsize(SRC_FILE)
    print(f"  saved: {size:,} bytes")
    print("  Done!")


if __name__ == '__main__':
    main()
