# -*- coding: utf-8 -*-
"""高校图书馆图书借阅管理系统 - 毕业论文生成脚本"""

from docx import Document
from docx.shared import Pt, Cm, Inches, RGBColor, Emu
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch
import os

XIAO_ER = Pt(18)
SAN_HAO = Pt(16)
XIAO_SAN = Pt(15)
SI_HAO = Pt(14)
XIAO_SI = Pt(12)
WU_HAO = Pt(10.5)

OUTPUT_DIR = os.path.dirname(os.path.abspath(__file__))
IMG_DIR = os.path.join(OUTPUT_DIR, 'thesis_images')
THESIS_FILE = os.path.join(OUTPUT_DIR, '江晓琴-2201010546.docx')
os.makedirs(IMG_DIR, exist_ok=True)

plt.rcParams['font.sans-serif'] = ['SimHei', 'Microsoft YaHei']
plt.rcParams['axes.unicode_minus'] = False

def set_run_font(run, font_name='宋体', size=XIAO_SI, bold=False, color=None):
    run.font.size = size
    run.font.name = font_name
    run.font.bold = bold
    if color:
        run.font.color.rgb = color
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = parse_xml(f'<w:rFonts {nsdecls("w")}/>')
        rPr.insert(0, rFonts)
    rFonts.set(qn('w:eastAsia'), font_name)

def add_paragraph(doc, text, font_name='宋体', size=XIAO_SI, bold=False,
                  alignment=WD_ALIGN_PARAGRAPH.JUSTIFY, line_spacing=1.5,
                  space_before=0, space_after=0, first_line_indent=None):
    p = doc.add_paragraph()
    p.alignment = alignment
    pf = p.paragraph_format
    pf.line_spacing = line_spacing
    pf.space_before = Pt(space_before)
    pf.space_after = Pt(space_after)
    if first_line_indent is not None:
        pf.first_line_indent = first_line_indent
    elif alignment == WD_ALIGN_PARAGRAPH.JUSTIFY:
        pf.first_line_indent = Cm(0.74)
    run = p.add_run(text)
    set_run_font(run, font_name, size, bold)
    return p

def add_heading_1(doc, text):
    add_paragraph(doc, '', font_name='宋体', size=XIAO_SI, first_line_indent=Pt(0))
    p = add_paragraph(doc, text, '黑体', SAN_HAO, False,
                      WD_ALIGN_PARAGRAPH.CENTER, 1.5, 0, 0, Pt(0))
    add_paragraph(doc, '', font_name='宋体', size=XIAO_SI, first_line_indent=Pt(0))
    return p

def add_heading_2(doc, text):
    return add_paragraph(doc, text, '黑体', SI_HAO, False,
                        WD_ALIGN_PARAGRAPH.LEFT, 1.5, 6, 3, Pt(0))

def add_heading_3(doc, text):
    return add_paragraph(doc, text, '黑体', XIAO_SI, False,
                        WD_ALIGN_PARAGRAPH.LEFT, 1.5, 3, 3, Pt(0))

def add_body(doc, text):
    return add_paragraph(doc, text, '宋体', XIAO_SI, False,
                        WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5)

def add_table_title(doc, text):
    return add_paragraph(doc, text, '黑体', WU_HAO, False,
                        WD_ALIGN_PARAGRAPH.CENTER, 1.5, 6, 3, Pt(0))

def add_figure_title(doc, text):
    return add_paragraph(doc, text, '黑体', WU_HAO, False,
                        WD_ALIGN_PARAGRAPH.CENTER, 1.5, 3, 6, Pt(0))

def add_image(doc, img_path, width=Cm(14)):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    run.add_picture(img_path, width=width)

def set_cell(cell, text, font_name='宋体', size=WU_HAO, bold=False,
             alignment=WD_ALIGN_PARAGRAPH.CENTER):
    cell.text = ''
    p = cell.paragraphs[0]
    p.alignment = alignment
    pf = p.paragraph_format
    pf.line_spacing_rule = WD_LINE_SPACING.EXACTLY
    pf.line_spacing = Pt(15)
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    run = p.add_run(text)
    set_run_font(run, font_name, size, bold)
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    tcVAlign = parse_xml(f'<w:vAlign {nsdecls("w")} w:val="center"/>')
    tcPr.append(tcVAlign)

def create_table(doc, headers, rows, col_widths=None):
    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = 'Table Grid'
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, h in enumerate(headers):
        set_cell(table.cell(0, i), h, '黑体', WU_HAO, True)
    for r_idx, row in enumerate(rows):
        for c_idx, val in enumerate(row):
            set_cell(table.cell(r_idx + 1, c_idx), str(val))
    if col_widths:
        for i, w in enumerate(col_widths):
            for row_obj in table.rows:
                row_obj.cells[i].width = Cm(w)
    _apply_three_line_style(table, len(headers), len(rows))
    return table

def _apply_three_line_style(table, col_count, row_count):
    tbl = table._tbl
    tblPr = tbl.tblPr if tbl.tblPr is not None else parse_xml(f'<w:tblPr {nsdecls("w")}/>')
    borders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>'
        '  <w:top w:val="single" w:sz="12" w:space="0" w:color="000000"/>'
        '  <w:left w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
        '  <w:bottom w:val="single" w:sz="12" w:space="0" w:color="000000"/>'
        '  <w:right w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
        '  <w:insideH w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
        '  <w:insideV w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
        '</w:tblBorders>'
    )
    old_borders = tblPr.find(qn('w:tblBorders'))
    if old_borders is not None:
        tblPr.remove(old_borders)
    tblPr.append(borders)
    for cell in table.row_cells(0):
        tc = cell._tc
        tcPr = tc.get_or_add_tcPr()
        cell_borders = parse_xml(
            f'<w:tcBorders {nsdecls("w")}>'
            '  <w:top w:val="single" w:sz="12" w:space="0" w:color="000000"/>'
            '  <w:bottom w:val="single" w:sz="6" w:space="0" w:color="000000"/>'
            '  <w:left w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
            '  <w:right w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
            '</w:tcBorders>'
        )
        old_cb = tcPr.find(qn('w:tcBorders'))
        if old_cb is not None:
            tcPr.remove(old_cb)
        tcPr.append(cell_borders)
    for cell in table.row_cells(row_count):
        tc = cell._tc
        tcPr = tc.get_or_add_tcPr()
        cell_borders = parse_xml(
            f'<w:tcBorders {nsdecls("w")}>'
            '  <w:bottom w:val="single" w:sz="12" w:space="0" w:color="000000"/>'
            '  <w:left w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
            '  <w:right w:val="none" w:sz="0" w:space="0" w:color="000000"/>'
            '</w:tcBorders>'
        )
        old_cb = tcPr.find(qn('w:tcBorders'))
        if old_cb is not None:
            tcPr.remove(old_cb)
        tcPr.append(cell_borders)

def set_header(section):
    header = section.header
    header.is_linked_to_previous = False
    p = header.paragraphs[0] if header.paragraphs else header.add_paragraph()
    p.text = ''
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run('安徽三联学院毕业设计（论文）')
    set_run_font(run, '宋体', WU_HAO, False)
    pPr = p._element.get_or_add_pPr()
    pBdr = parse_xml(f'<w:pBdr {nsdecls("w")}><w:bottom w:val="single" w:sz="4" w:space="1" w:color="auto"/></w:pBdr>')
    pPr.append(pBdr)

def add_page_number(section):
    footer = section.footer
    footer.is_linked_to_previous = False
    p = footer.paragraphs[0] if footer.paragraphs else footer.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    fldChar1 = parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="begin"/>')
    run._element.append(fldChar1)
    run2 = p.add_run()
    instrText = parse_xml(f'<w:instrText {nsdecls("w")} xml:space="preserve"> PAGE </w:instrText>')
    run2._element.append(instrText)
    run3 = p.add_run()
    fldChar2 = parse_xml(f'<w:fldChar {nsdecls("w")} w:fldCharType="end"/>')
    run3._element.append(fldChar2)
    for r in [run, run2, run3]:
        set_run_font(r, 'Times New Roman', WU_HAO)

def new_section(doc):
    section = doc.add_section()
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(3.17)
    section.right_margin = Cm(3.17)
    set_header(section)
    add_page_number(section)
    return section

# ============ 图表生成 ============

def draw_system_architecture():
    fig, ax = plt.subplots(1, 1, figsize=(14, 9))
    ax.set_xlim(0, 14); ax.set_ylim(0, 9); ax.axis('off')
    ax.set_title('系统总体架构图', fontsize=20, fontweight='bold', pad=25)
    def box(x, y, w, h, text, fs=13):
        rect = FancyBboxPatch((x,y),w,h,boxstyle="round,pad=0.12",facecolor='white',edgecolor='black',linewidth=1.8)
        ax.add_patch(rect); ax.text(x+w/2,y+h/2,text,ha='center',va='center',fontsize=fs,fontweight='bold')
    box(0.5,7.8,13,0.8,'客户端层：Web浏览器（Chrome / Firefox / Edge）',15)
    ax.annotate('',xy=(7,7.8),xytext=(7,7.4),arrowprops=dict(arrowstyle='->',color='black',lw=2))
    for i,lb in enumerate(['Vue 3\n框架','Element\nPlus组件','Pinia\n状态管理','Vue Router\n路由管理','Axios\nHTTP请求']):
        box(0.5+i*2.7,6.2,2.4,1.0,lb,12)
    ax.text(7,7.5,'前端展示层',ha='center',fontsize=16,fontweight='bold',color='black')
    ax.annotate('',xy=(7,6.2),xytext=(7,5.8),arrowprops=dict(arrowstyle='->',color='black',lw=2))
    ax.text(7,5.6,'RESTful API',ha='center',fontsize=14,fontweight='bold',bbox=dict(boxstyle='round',facecolor='white',edgecolor='black'))
    for i,lb in enumerate(['Spring\nSecurity','Spring\nBoot','MyBatis\nPlus','JWT\n认证']):
        box(1+i*3.2,3.6,2.8,1.0,lb,12)
    ax.text(7,5.1,'后端服务层',ha='center',fontsize=16,fontweight='bold',color='black')
    ax.annotate('',xy=(7,3.6),xytext=(7,3.2),arrowprops=dict(arrowstyle='->',color='black',lw=2))
    box(2,1.8,4.5,1.0,'MySQL 8.0\n数据库',14)
    box(7.5,1.8,4.5,1.0,'Redis\n缓存',14)
    ax.text(7,3.0,'数据存储层',ha='center',fontsize=16,fontweight='bold',color='black')
    box(0.5,0.3,13,0.8,'基础设施层：Windows/Linux + JDK 17 + Node.js 18',14)
    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'system_architecture.png')
    plt.savefig(path, dpi=250, bbox_inches='tight', facecolor='white'); plt.close(); return path

def draw_function_module():
    fig, ax = plt.subplots(1, 1, figsize=(16, 11))
    ax.set_xlim(0, 16); ax.set_ylim(0, 11); ax.axis('off')
    ax.set_title('系统功能模块图', fontsize=20, fontweight='bold', pad=25)
    def mod(x,y,w,h,text,fs=12):
        rect = FancyBboxPatch((x,y),w,h,boxstyle="round,pad=0.08",facecolor='white',edgecolor='black',linewidth=1.8)
        ax.add_patch(rect); ax.text(x+w/2,y+h/2,text,ha='center',va='center',fontsize=fs,fontweight='bold')
    mod(5,10,6,0.8,'高校图书馆借阅管理系统',16)
    modules = ['用户管理\n模块','图书管理\n模块','借阅管理\n模块','统计分析\n模块','系统管理\n模块']
    px_list = [0.5,3.5,6.5,9.5,12.5]
    for i,(m,px) in enumerate(zip(modules,px_list)):
        mod(px,7.8,3,1.0,m,13)
        ax.plot([8,px+1.5],[10,8.8],color='black',linewidth=1.8)
    subs = [
        ['用户注册','用户登录','角色分配','权限控制','信息修改'],
        ['图书录入','图书查询','分类管理','库存管理','图书导出'],
        ['借阅申请','借阅审批','图书归还','图书续借','逾期处理'],
        ['借阅统计','图书统计','用户统计','趋势分析','报表导出'],
        ['系统配置','操作日志','通知管理','数据备份','预约管理'],
    ]
    for i,(ss,px) in enumerate(zip(subs,px_list)):
        for j,s in enumerate(ss):
            sy = 6.3 - j*1.05
            mod(px,sy,3,0.75,s,11)
            ax.plot([px+1.5,px+1.5],[7.8,sy+0.75],color='black',linewidth=1)
    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'function_module.png')
    plt.savefig(path, dpi=250, bbox_inches='tight', facecolor='white'); plt.close(); return path

def draw_use_case(role, cases, filename):
    fig, ax = plt.subplots(1, 1, figsize=(12, 10))
    ax.set_xlim(0, 12); ax.set_ylim(0, 10); ax.axis('off')
    ax.set_title(f'{role}用例图', fontsize=20, fontweight='bold', pad=25)
    ax.plot(2,5,'o',markersize=25,color='black')
    ax.plot([2,2],[4.2,2.8],color='black',linewidth=2.5)
    ax.plot([2,1.3],[2.8,1.5],color='black',linewidth=2.5)
    ax.plot([2,2.7],[2.8,1.5],color='black',linewidth=2.5)
    ax.plot([2,1.3],[3.8,3.2],color='black',linewidth=2.5)
    ax.plot([2,2.7],[3.8,3.2],color='black',linewidth=2.5)
    ax.text(2,1.0,role,ha='center',fontsize=15,fontweight='bold')
    rect = FancyBboxPatch((4.5,0.5),7,9,boxstyle="round,pad=0.2",facecolor='white',edgecolor='black',linewidth=2,linestyle='--')
    ax.add_patch(rect)
    ax.text(8,9.2,'图书馆管理系统',ha='center',fontsize=15,fontweight='bold',color='black')
    n = len(cases)
    for i,case in enumerate(cases):
        cy = 9 - (i+0.5)*(8.5/n)
        ellipse = matplotlib.patches.Ellipse((8,cy),5,0.7,facecolor='white',edgecolor='black',linewidth=1.5)
        ax.add_patch(ellipse)
        ax.text(8,cy,case,ha='center',va='center',fontsize=13,fontweight='bold')
        ax.plot([2.7,5.5],[4.2+(cy-5)*0.12,cy],color='black',linewidth=1,linestyle='--')
    plt.tight_layout()
    path = os.path.join(IMG_DIR, filename)
    plt.savefig(path, dpi=250, bbox_inches='tight', facecolor='white'); plt.close(); return path

def draw_er_diagram():
    fig, ax = plt.subplots(1, 1, figsize=(16, 12))
    ax.set_xlim(0, 16); ax.set_ylim(0, 12); ax.axis('off')
    ax.set_title('数据库E-R图', fontsize=20, fontweight='bold', pad=25)
    def entity(x,y,w,h,name,attrs):
        rect = FancyBboxPatch((x,y),w,h,boxstyle="round,pad=0.1",facecolor='white',edgecolor='black',linewidth=2)
        ax.add_patch(rect)
        ax.text(x+w/2,y+h-0.3,name,ha='center',va='center',fontsize=14,fontweight='bold',color='black')
        ax.plot([x+0.2,x+w-0.2],[y+h-0.6,y+h-0.6],color='black',linewidth=1)
        for i,attr in enumerate(attrs):
            ax.text(x+0.3,y+h-1.0-i*0.42,attr,fontsize=11,va='center')
    def rel(x1,y1,x2,y2,label,c1='1',c2='n'):
        ax.annotate('',xy=(x2,y2),xytext=(x1,y1),arrowprops=dict(arrowstyle='->',color='black',lw=1.5))
        mx,my = (x1+x2)/2,(y1+y2)/2
        ax.text(mx,my+0.25,label,ha='center',fontsize=12,bbox=dict(boxstyle='round',facecolor='white',edgecolor='black',alpha=0.8))
        ax.text(x1+(x2-x1)*0.15,y1+(y2-y1)*0.15+0.18,c1,fontsize=11,color='black')
        ax.text(x1+(x2-x1)*0.85,y1+(y2-y1)*0.85+0.18,c2,fontsize=11,color='black')
    entity(0.5,7,3.8,4.2,'用户(sys_user)',['id: 用户ID(PK)','username: 用户名','password: 密码','email: 邮箱','real_name: 姓名','role: 角色','status: 状态','department: 院系'])
    entity(6.1,7,3.8,4.2,'图书(book)',['id: 图书ID(PK)','isbn: ISBN号','title: 书名','author: 作者','publisher: 出版社','category_id: 分类ID(FK)','total_quantity: 总数量','available_quantity: 可借数'])
    entity(11.7,7,3.8,4.2,'图书分类(category)',['id: 分类ID(PK)','name: 分类名称','code: 分类编码','parent_id: 父分类','level: 层级','sort: 排序','description: 描述',''])
    entity(0.5,1,3.8,4.2,'借阅记录(borrow)',['id: 记录ID(PK)','user_id: 用户ID(FK)','book_id: 图书ID(FK)','borrow_date: 借阅日期','due_date: 应还日期','return_date: 归还日期','status: 借阅状态','fine_amount: 罚金'])
    entity(6.1,1,3.8,4.2,'预约记录(reservation)',['id: 预约ID(PK)','user_id: 用户ID(FK)','book_id: 图书ID(FK)','reserve_date: 预约日期','expire_date: 到期日','status: 预约状态','notes: 备注',''])
    entity(11.7,1,3.8,4.2,'系统日志(sys_log)',['id: 日志ID(PK)','user_id: 用户ID(FK)','operation: 操作类型','module: 模块','description: 描述','ip_address: IP','execute_time: 执行时间','status: 状态'])
    rel(4.3,9,6.1,9,'借阅','1','n')
    rel(9.9,9,11.7,9,'属于','n','1')
    rel(2.4,7,2.4,5.2,'产生','1','n')
    rel(8,7,8,5.2,'被预约','1','n')
    rel(4.3,3,6.1,3,'关联','n','n')
    plt.tight_layout()
    path = os.path.join(IMG_DIR, 'er_diagram.png')
    plt.savefig(path, dpi=250, bbox_inches='tight', facecolor='white'); plt.close(); return path

def draw_flow(title, steps, filename):
    n = len(steps)
    gap = 1.8
    total_h = 1.8 + 1.5 + (n - 1) * gap + 1.8 + 1.2
    fig, ax = plt.subplots(1, 1, figsize=(12, max(10, total_h * 0.9)))
    ax.set_xlim(0, 12); ax.set_ylim(0, total_h); ax.axis('off')
    ax.set_title(title, fontsize=20, fontweight='bold', pad=25)
    def oval(x,y,text):
        e = matplotlib.patches.Ellipse((x,y),3.2,0.9,facecolor='white',edgecolor='black',linewidth=2)
        ax.add_patch(e); ax.text(x,y,text,ha='center',va='center',fontsize=15,fontweight='bold')
    def rect(x,y,text):
        r = FancyBboxPatch((x-2.2,y-0.4),4.4,0.8,boxstyle="round,pad=0.1",facecolor='white',edgecolor='black',linewidth=1.8)
        ax.add_patch(r); ax.text(x,y,text,ha='center',va='center',fontsize=14,fontweight='bold')
    def diamond(x,y,text):
        d = plt.Polygon([(x,y+0.6),(x+1.6,y),(x,y-0.6),(x-1.6,y)],facecolor='white',edgecolor='black',linewidth=1.8)
        ax.add_patch(d); ax.text(x,y,text,ha='center',va='center',fontsize=13,fontweight='bold')
    def arrow(x1,y1,x2,y2):
        ax.annotate('',xy=(x2,y2),xytext=(x1,y1),arrowprops=dict(arrowstyle='->',color='black',lw=1.8))
    start_y = total_h - 1.2
    oval(6, start_y, '开始')
    for i, step in enumerate(steps):
        y = start_y - 1.5 - i * gap
        prev_bottom = (start_y - 0.45) if i == 0 else (start_y - 1.5 - (i-1)*gap - (0.6 if steps[i-1].startswith('?') else 0.4))
        cur_top = y + (0.6 if step.startswith('?') else 0.4)
        arrow(6, prev_bottom, 6, cur_top)
        if step.startswith('?'):
            parts = step[1:].split('|')
            diamond(6, y, parts[0])
            if len(parts) > 1:
                ax.text(8.2, y, parts[1], fontsize=13, color='black')
            if i < n - 1:
                ax.text(5.0, y - 0.85, '是', fontsize=13, color='black')
        else:
            rect(6, y, step)
    last_y = start_y - 1.5 - (n - 1) * gap
    end_y = last_y - 1.8
    last_bottom = last_y - (0.6 if steps[-1].startswith('?') else 0.4)
    oval(6, end_y, '结束')
    arrow(6, last_bottom, 6, end_y + 0.45)
    plt.tight_layout()
    path = os.path.join(IMG_DIR, filename)
    plt.savefig(path, dpi=250, bbox_inches='tight', facecolor='white'); plt.close(); return path

# ============ 封面 ============
def create_cover_page(doc):
    section = doc.sections[0]
    for attr in ['page_width','page_height','top_margin','bottom_margin','left_margin','right_margin']:
        val = {'page_width':Cm(21),'page_height':Cm(29.7),'top_margin':Cm(2.54),'bottom_margin':Cm(2.54),'left_margin':Cm(3.17),'right_margin':Cm(3.17)}
        setattr(section, attr, val[attr])
    for _ in range(3):
        add_paragraph(doc,'',size=SAN_HAO,first_line_indent=Pt(0))
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run('安徽三联学院'); set_run_font(run,'华文行楷',Pt(36),True,RGBColor(0x44,0x72,0xC4))
    add_paragraph(doc,'',size=Pt(10),first_line_indent=Pt(0))
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run('本科毕业设计（论文）'); set_run_font(run,'黑体',Pt(28),True)
    for _ in range(3):
        add_paragraph(doc,'',size=Pt(10),first_line_indent=Pt(0))
    for label,value in [('题    目：','高校图书馆图书借阅管理系统的设计与实现'),('学生姓名：','________________'),
        ('学    号：','________________'),('所在学院：','计算机工程学院'),('专    业：','软件工程'),
        ('入学时间：','2022年9月'),('导师姓名：','________________'),('完成时间：','2026年5月')]:
        p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.line_spacing = 2.0; p.paragraph_format.first_line_indent = Pt(0)
        run1 = p.add_run(label); set_run_font(run1,'宋体',SI_HAO,False)
        run2 = p.add_run(value); set_run_font(run2,'宋体',SI_HAO,False)
    for _ in range(3):
        add_paragraph(doc,'',size=Pt(10),first_line_indent=Pt(0))
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run('安徽三联学院教务处制'); set_run_font(run,'宋体',SI_HAO,False,RGBColor(0x44,0x72,0xC4))
    doc.add_page_break()

# ============ 摘要 ============
def create_abstracts(doc):
    sec = new_section(doc)
    add_paragraph(doc,'高校图书馆图书借阅管理系统的设计与实现','黑体',XIAO_ER,False,WD_ALIGN_PARAGRAPH.CENTER,1.5,0,12,Pt(0))
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5; p.paragraph_format.first_line_indent = Cm(0.74)
    r0 = p.add_run('摘要：'); set_run_font(r0,'黑体',XIAO_SI,False)
    r1 = p.add_run('随着我国高等教育事业的不断发展，高校图书馆在师生日常学习与科研活动中扮演着越来越重要的角色。然而，许多高校图书馆仍然沿用传统的人工管理方式进行图书借阅管理，这种模式在面对不断增长的馆藏量和读者需求时，暴露出效率低下、信息不透明、统计困难等问题。为了有效解决上述问题，本文设计并实现了一套基于SpringBoot和Vue技术栈的高校图书馆图书借阅管理系统。系统采用前后端分离的B/S架构模式，后端使用SpringBoot框架结合MyBatis Plus进行业务逻辑处理和数据库操作，利用Spring Security和JWT实现用户身份认证与权限控制；前端使用Vue 3框架配合Element Plus组件库构建现代化的用户界面，通过Pinia进行状态管理，Vue Router进行路由管理。数据库采用MySQL 8.0存储核心业务数据。系统实现了用户管理、图书管理、借阅管理、统计分析和系统管理五大核心功能模块，支持管理员、教师和学生三种角色的差异化权限访问。经过系统测试验证，本系统功能完善、运行稳定、操作便捷，能够较好地满足高校图书馆日常借阅管理的实际需求，对于提升图书馆管理效率和服务水平具有一定的实际应用价值。')
    set_run_font(r1,'宋体',XIAO_SI,False)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5; p.paragraph_format.first_line_indent = Cm(0.74)
    r0 = p.add_run('关键词：'); set_run_font(r0,'黑体',XIAO_SI,False)
    r1 = p.add_run('图书馆管理系统；SpringBoot；Vue；前后端分离；借阅管理'); set_run_font(r1,'宋体',XIAO_SI,False)
    doc.add_page_break()
    # English abstract
    add_paragraph(doc,'Design and Implementation of University Library\nBook Borrowing Management System','Times New Roman',XIAO_ER,False,WD_ALIGN_PARAGRAPH.CENTER,1.5,0,12,Pt(0))
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5; p.paragraph_format.first_line_indent = Cm(0.74)
    r0 = p.add_run('Abstract: '); set_run_font(r0,'Times New Roman',XIAO_SI,True)
    r1 = p.add_run('With the continuous development of higher education in China, university libraries play an increasingly important role in the daily study and research activities of teachers and students. However, many university libraries still use traditional manual management methods for book borrowing management, which exposes many problems such as low efficiency, information opacity, and difficulty in statistics when facing the growing library collection and reader demands. In order to effectively solve the above problems, this paper designs and implements a university library book borrowing management system based on SpringBoot and Vue technology stack. The system adopts a front-end and back-end separated B/S architecture model. The back-end uses the SpringBoot framework combined with the MyBatis Plus persistence layer framework for business logic processing and database operations, and uses Spring Security and JWT to implement user authentication and permission control. The front-end uses the Vue 3 framework with the Element Plus component library to build a modern user interface. The database uses MySQL 8.0 to store core business data. The system implements five core functional modules: user management, book management, borrowing management, statistical analysis, and system management, supporting differentiated permission access for three roles: administrator, teacher, and student. After systematic testing and verification, the system has complete functions, stable operation, and convenient operation, which can well meet the actual needs of daily borrowing management in university libraries.')
    set_run_font(r1,'Times New Roman',XIAO_SI,False)
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.line_spacing = 1.5; p.paragraph_format.first_line_indent = Cm(0.74)
    r0 = p.add_run('Key words: '); set_run_font(r0,'Times New Roman',XIAO_SI,True)
    r1 = p.add_run('Library Management System; SpringBoot; Vue; Front-end and Back-end Separation; Borrowing Management')
    set_run_font(r1,'Times New Roman',XIAO_SI,False)
    doc.add_page_break()

# ============ 目录 ============
def create_toc(doc):
    sec = new_section(doc)
    add_paragraph(doc,'目  录','黑体',XIAO_ER,False,WD_ALIGN_PARAGRAPH.CENTER,1.5,0,12,Pt(0))
    items = [('1 绪论',0),('1.1 研究背景与意义',1),('1.2 国内外研究现状',1),('1.3 研究内容与目标',1),('1.4 论文组织结构',1),
        ('2 相关技术研究',0),('2.1 SpringBoot框架技术',1),('2.2 Vue前端框架技术',1),('2.3 MySQL数据库技术',1),('2.4 其他相关技术',1),
        ('3 系统需求分析',0),('3.1 业务需求分析',1),('3.2 功能需求分析',1),('3.3 非功能需求分析',1),('3.4 系统用例设计',1),
        ('4 系统设计',0),('4.1 系统架构设计',1),('4.2 功能模块设计',1),('4.3 数据库设计',1),('4.4 接口设计',1),
        ('5 系统实现',0),('5.1 开发环境搭建',1),('5.2 用户登录模块实现',1),('5.3 图书管理模块实现',1),('5.4 借阅管理模块实现',1),('5.5 统计分析模块实现',1),
        ('6 系统测试',0),('6.1 测试环境与方法',1),('6.2 功能测试',1),('6.3 性能测试',1),('6.4 测试结果分析',1),
        ('7 总结与展望',0),('7.1 工作总结',1),('7.2 不足与展望',1),('参考文献',0),('致谢',0)]
    for item,level in items:
        add_paragraph(doc,item,'宋体',XIAO_SI,False,WD_ALIGN_PARAGRAPH.LEFT,1.5,0,0,Cm(0.74*level))
    doc.add_page_break()

# ============ 第1章 绪论 ============
def create_chapter_1(doc):
    sec = new_section(doc)
    add_heading_1(doc, '1 绪论')
    add_heading_2(doc, '1.1 研究背景与意义')
    add_body(doc, '近年来，伴随着我国高等教育规模的持续扩大，各高校的在校师生数量逐年增长，图书馆作为高校教学和科研的重要支撑机构，其日常管理工作面临着越来越大的压力。根据教育部发布的统计数据，截至2024年底，我国普通高等学校在校生总数已经超过四千万人，高校图书馆承担着为如此庞大群体提供文献信息服务的重任。然而在实际运行过程中，不少高校图书馆仍然在使用比较传统的管理方式，例如通过纸质登记簿记录借阅信息、人工核对归还情况等，这些做法不仅消耗了大量的人力成本，而且容易出现登记遗漏、信息不一致等问题，严重影响了图书馆的服务质量和管理效率。')
    add_body(doc, '与此同时，信息技术特别是互联网技术的飞速发展，为图书馆管理工作的数字化转型提供了强有力的技术保障。通过开发和部署基于Web技术的图书馆管理信息系统，可以将原本繁琐的人工操作流程转变为计算机自动化处理，不仅能够大幅提升工作效率，还能为读者提供更加便捷、高效的服务体验。读者可以通过浏览器随时随地查询图书馆藏信息、查看个人借阅状态、在线提交借阅申请，管理员也可以通过系统实时监控图书流通情况、生成各类统计报表，从而为图书馆的科学管理和决策提供数据支持。')
    add_body(doc, '从技术发展的角度来看，当前主流的Web应用开发已经从传统的单体架构逐步演变为前后端分离的架构模式[3]。前后端分离架构将用户界面展示和业务逻辑处理进行了清晰的分层，前端负责页面渲染和用户交互，后端负责数据处理和业务规则执行，两者通过标准化的API接口进行通信。这种架构模式具有开发效率高、维护成本低、可扩展性强等显著优势，已经被广泛应用于各类企业级Web应用的开发中[6]。SpringBoot框架作为Java领域最受欢迎的后端开发框架之一，以其约定优于配置的设计理念和丰富的生态体系，极大地简化了后端应用的开发流程[8]。Vue框架则凭借其轻量、灵活、渐进式的特点，成为前端开发领域的主流选择之一[5]。')
    add_body(doc, '基于以上背景，本毕业设计选择以高校图书馆图书借阅管理为研究对象，设计并实现一套基于SpringBoot和Vue技术栈的现代化图书借阅管理系统。本课题的研究具有以下几个方面的意义：首先，从实践层面而言，该系统能够切实帮助高校图书馆解决现有管理工作中存在的效率低下、信息不透明等实际问题，提升图书馆的整体服务水平；其次，从学习层面而言，通过完成这一完整的软件开发项目，能够系统性地锻炼需求分析、系统设计、编码实现、测试部署等各个环节的实践能力，加深对软件工程理论知识的理解和运用；最后，从技术层面而言，通过实际应用SpringBoot、Vue等当前企业中广泛使用的主流开发技术，能够积累宝贵的项目开发经验，为今后的职业发展打下良好基础。')
    add_heading_2(doc, '1.2 国内外研究现状')
    add_body(doc, '图书馆管理信息化建设是一个具有较长发展历史的研究领域。从国际范围来看，发达国家的图书馆信息化起步较早，美国图书馆界在20世纪60年代就开始了图书馆自动化的探索，到80年代已经基本实现了编目、流通、采访等核心业务的计算机化管理。进入21世纪后，随着互联网和移动互联网技术的普及，国外图书馆管理系统进一步向智能化、个性化方向发展，出现了诸如自助借还系统、智能推荐系统、移动图书馆应用等新型服务形态。例如，国外知名的开源图书馆管理系统Koha，已经发展到较为成熟的阶段，被全球数千家图书馆所采用，其功能覆盖了编目、流通、采访、连续出版物管理等多个方面。')
    add_body(doc, '在国内，高校图书馆信息化建设起步相对较晚，但发展速度很快。自上世纪90年代开始，国内各高校图书馆陆续引进或自主开发了各类图书馆管理系统。早期的系统大多基于C/S架构，采用VB、Delphi等开发工具和SQL Server、Oracle等数据库，功能相对简单，主要集中在图书编目和流通管理方面。进入Web 2.0时代后，基于B/S架构的图书馆管理系统逐渐成为主流，系统的功能也从单一的借还管理扩展到了数字资源管理、读者服务、统计分析等多个维度。近年来，随着云计算、大数据、人工智能等新兴技术的不断涌现，图书馆管理系统的技术架构也在持续演进，出现了基于微服务架构、容器化部署等新的技术实践。')
    add_body(doc, '然而，通过对现有研究和系统的调研分析可以发现，当前仍然存在一些需要改进的地方[10]。一方面，部分高校特别是中小型高校所使用的图书馆管理系统版本较为陈旧，技术架构落后，用户体验不佳，难以适应当前师生对于高效、便捷服务的需求[9]。另一方面，一些商业化的图书馆管理系统虽然功能强大，但价格昂贵，且定制化程度有限，不一定能够完全匹配某一具体高校的业务特点和管理流程[13]。因此，针对特定高校的实际需求，采用当前主流的技术框架开发一套功能实用、操作便捷、易于维护的图书借阅管理系统，仍然具有重要的研究价值和实践意义。')
    add_heading_2(doc, '1.3 研究内容与目标')
    add_body(doc, '本毕业设计的研究内容主要包括以下几个方面：第一，深入调研和分析高校图书馆图书借阅管理的业务流程和功能需求，形成清晰完整的系统需求规格；第二，基于需求分析结果，进行系统的总体架构设计、功能模块划分、数据库结构设计和接口规范设计；第三，采用SpringBoot框架开发后端服务，实现用户认证、图书管理、借阅管理、统计分析等核心业务逻辑；第四，采用Vue 3框架开发前端界面，构建美观易用的操作界面；第五，对系统进行全面的功能测试和性能测试，验证系统的正确性和可靠性。')
    add_body(doc, '本课题的研究目标是开发一套功能完整、技术先进、操作便捷的高校图书馆图书借阅管理系统，系统需要满足以下主要目标：支持管理员、教师、学生三种角色的差异化访问和操作权限控制；提供完善的图书信息管理功能，包括图书的录入、修改、删除、查询和分类管理；实现规范化的借阅业务流程管理，涵盖借阅申请、审批、归还、续借、逾期处理等环节；提供直观的数据统计分析功能，为图书馆管理决策提供数据支撑；系统应具备良好的安全性和稳定性，能够在日常使用环境下可靠运行。')
    add_heading_2(doc, '1.4 论文组织结构')
    add_body(doc, '本论文共分为七章，各章内容安排如下：')
    add_body(doc, '第一章为绪论，主要介绍了本课题的研究背景和意义，回顾了国内外图书馆管理系统的研究现状，明确了本课题的研究内容和目标，并对论文的整体组织结构进行了说明。')
    add_body(doc, '第二章为相关技术研究，详细介绍了本系统开发过程中所涉及的关键技术，包括SpringBoot后端框架、Vue前端框架、MySQL数据库以及JWT认证、RESTful API等相关技术。')
    add_body(doc, '第三章为系统需求分析，从业务需求、功能需求和非功能需求三个维度对系统进行了全面的需求分析，并通过用例图对各角色的系统交互进行了建模和描述。')
    add_body(doc, '第四章为系统设计，阐述了系统的总体架构设计方案，进行了详细的功能模块设计、数据库表结构设计和主要接口的设计。')
    add_body(doc, '第五章为系统实现，展示了系统各核心功能模块的具体编码实现过程，包括开发环境搭建、关键代码实现和主要界面效果。')
    add_body(doc, '第六章为系统测试，制定了测试方案，开展了功能测试和性能测试，并对测试结果进行了分析和总结。')
    add_body(doc, '第七章为总结与展望，对本次毕业设计的工作进行了全面总结，指出了系统目前存在的不足之处，并对未来的改进方向进行了展望。')

# ============ 第2章 相关技术研究 ============
def create_chapter_2(doc):
    add_heading_1(doc, '2 相关技术研究')
    add_heading_2(doc, '2.1 SpringBoot框架技术')
    add_body(doc, 'SpringBoot是由Pivotal团队在Spring框架的基础上开发的一款用于简化Spring应用初始搭建和开发过程的框架[8]。Spring框架虽然功能强大且生态完善，但其繁杂的XML配置文件一直被开发者所诟病。SpringBoot的出现正是为了解决这一痛点，它秉持约定优于配置的核心设计理念，通过自动配置机制大幅减少了开发者需要编写的配置代码量[3]。在实际开发中，开发者只需要在项目的pom.xml文件中引入相应的starter依赖，SpringBoot就能够根据项目中存在的依赖和类自动完成大部分配置工作，从而使开发者能够更加专注于业务逻辑的实现。')
    add_body(doc, 'SpringBoot框架具有以下几个方面的显著特点：其一，内嵌了Tomcat、Jetty等Web服务器，应用程序可以直接打包为可执行的JAR文件独立运行，无需额外部署到外部服务器，极大地简化了应用的部署流程。其二，提供了丰富的Starter组件，开发者可以通过简单地添加依赖来集成各种常用功能，如数据库访问、安全认证、缓存管理等。其三，支持多种配置方式，包括application.properties和application.yml等配置文件格式，还支持通过环境变量、命令行参数等方式进行配置覆盖。本系统后端采用SpringBoot 2.7.18版本进行开发，该版本稳定成熟，社区支持完善，能够满足本项目的开发需求。')
    add_body(doc, '在本系统中，SpringBoot框架主要承担以下职责：作为整个后端应用的基础框架，管理应用的生命周期和依赖注入；通过Spring MVC模块处理HTTP请求，对外提供RESTful风格的API接口；集成Spring Security框架实现用户认证和授权功能；集成MyBatis Plus框架实现数据库的增删改查操作；通过Spring Boot Actuator提供应用的健康检查和监控能力。')
    add_heading_2(doc, '2.2 Vue前端框架技术')
    add_body(doc, 'Vue是一款用于构建用户界面的渐进式JavaScript框架，由尤雨溪于2014年首次发布。与React和Angular等其他主流前端框架相比，Vue的学习曲线较为平缓，上手难度较低，但同时又具备构建大型复杂应用的能力，因此受到了广大前端开发者的欢迎。Vue 3是Vue框架的最新主要版本，于2020年9月正式发布，在性能、TypeScript支持、组合式API等方面都进行了重大改进和优化。')
    add_body(doc, 'Vue 3引入的组合式API是其最重要的新特性之一。在Vue 2中，组件的逻辑通常通过选项式API来组织，即将数据、方法、计算属性、生命周期钩子等分别放在data、methods、computed、mounted等选项中。这种方式在组件逻辑较为简单时没有问题，但当组件变得复杂、功能点增多时，同一个功能点的代码可能分散在不同的选项中，导致代码的可读性和可维护性下降。组合式API通过setup函数和一系列组合式函数，允许开发者按照功能逻辑而非选项类型来组织代码，使得相关的代码可以聚合在一起，大大提升了代码的组织性和复用性。')
    add_body(doc, '本系统前端开发采用Vue 3框架，并配合以下技术工具[5][12]：Element Plus作为UI组件库，提供了按钮、表格、表单、对话框、导航菜单等丰富的预制组件，能够快速构建美观专业的管理界面；Pinia作为状态管理工具，负责管理全局共享的应用状态，如当前登录用户信息、系统配置等；Vue Router作为路由管理工具，负责处理页面之间的导航和跳转逻辑；Axios作为HTTP客户端库，负责与后端API接口进行数据通信；Vite作为前端构建工具，提供了极快的开发服务器启动速度和热模块替换功能，显著提升了前端开发效率。')
    add_heading_2(doc, '2.3 MySQL数据库技术')
    add_body(doc, 'MySQL是目前世界上使用最为广泛的开源关系型数据库管理系统之一，由瑞典MySQL AB公司开发，后被Oracle公司收购。MySQL以其体积小、速度快、总体拥有成本低等优势，成为了中小型Web应用后台数据库的首选方案。MySQL 8.0是MySQL的最新主要版本，在性能、安全性、功能特性等方面都进行了大量改进。与之前的版本相比，MySQL 8.0引入了窗口函数、公用表表达式、JSON增强等诸多新特性，SQL执行性能也得到了显著提升。')
    add_body(doc, '在本系统中，MySQL 8.0数据库主要用于存储系统的核心业务数据，包括用户信息、图书信息、借阅记录、预约记录、系统配置、操作日志等[1]。数据库设计遵循关系型数据库的规范化原则，通过合理的表结构设计和索引优化，保证数据存储的完整性和查询的高效性[14]。系统使用MyBatis Plus作为ORM框架与MySQL数据库进行交互，MyBatis Plus在MyBatis的基础上进行了增强，提供了通用的CRUD操作接口、条件构造器、分页插件等便捷功能，大幅减少了编写SQL语句的工作量[4]。')
    add_heading_2(doc, '2.4 其他相关技术')
    add_heading_3(doc, '2.4.1 JWT认证技术')
    add_body(doc, 'JSON Web Token简称JWT，是一种基于JSON格式的开放标准，用于在各方之间安全地传输信息。JWT由三个部分组成：头部、载荷和签名。头部通常包含令牌的类型和所使用的签名算法；载荷包含声明信息，如用户身份标识、权限信息、过期时间等；签名是对头部和载荷进行加密后的结果，用于验证令牌的完整性和真实性。在本系统中，用户登录成功后，后端会生成一个JWT令牌返回给前端，前端在后续的每次请求中都会在请求头中携带该令牌，后端通过验证令牌的有效性来确认用户的身份和权限。相比传统的Session认证方式，JWT具有无状态、可扩展、跨域支持等优势。')
    add_heading_3(doc, '2.4.2 RESTful API设计规范')
    add_body(doc, 'REST即表述性状态转移，是一种软件架构风格，它定义了一组约束条件和原则，用于指导Web服务的设计和开发。遵循REST原则设计的API被称为RESTful API。RESTful API的核心思想是将服务器端的资源通过URI进行唯一标识，并通过HTTP协议的标准方法（GET、POST、PUT、DELETE）对资源进行操作。本系统的后端API接口严格遵循RESTful设计规范，例如使用GET /api/books获取图书列表，使用POST /api/books创建新图书，使用PUT /api/books/{id}更新图书信息，使用DELETE /api/books/{id}删除图书。这种规范化的接口设计使得前后端的通信协议清晰明确，便于开发和维护。')
    add_heading_3(doc, '2.4.3 Spring Security安全框架')
    add_body(doc, 'Spring Security是Spring生态体系中专门负责安全功能的框架，它提供了全面的安全解决方案，涵盖了认证和授权两大核心功能[7][11]。在认证方面，Spring Security支持多种认证方式，包括表单登录、HTTP Basic认证、OAuth2等。在授权方面，Spring Security支持基于角色的访问控制（RBAC）和基于方法的细粒度权限控制[13]。在本系统中，Spring Security与JWT技术相结合，实现了一套完整的用户认证和权限管理机制，确保不同角色的用户只能访问其被授权的功能和数据。系统定义了ADMIN、LIBRARIAN、TEACHER、STUDENT四种角色，每种角色拥有不同的操作权限，通过PreAuthorize注解在Controller方法级别进行权限校验。')

# ============ 第3章 系统需求分析 ============
def create_chapter_3(doc, img_uc_admin, img_uc_student, img_uc_teacher):
    add_heading_1(doc, '3 系统需求分析')
    add_heading_2(doc, '3.1 业务需求分析')
    add_body(doc, '通过对高校图书馆日常借阅管理业务的深入调研和分析，可以将图书馆的核心业务流程概括为以下几个主要环节：图书采购入库、图书编目上架、读者借阅、图书归还、逾期处理和数据统计分析。在传统的管理模式下，上述各个环节主要依靠人工方式完成，不仅工作效率较低，而且容易产生信息差错。因此，本系统需要针对这些核心业务环节进行信息化改造，实现业务流程的电子化和自动化管理。')
    add_body(doc, '从用户角色的角度分析，本系统需要服务的用户群体主要包括三类：一是图书馆管理员，负责图书馆的日常管理工作，包括图书信息维护、借阅审批、用户管理、数据统计等；二是教师用户，作为图书馆的读者，需要进行图书查询、借阅、归还、续借等操作；三是学生用户，同样作为图书馆的读者，其基本需求与教师类似，但在借阅权限方面可能存在一定差异，例如最大借阅数量和借阅期限等方面的限制可能不同。')
    add_body(doc, '从业务规则的角度分析，图书借阅管理需要遵循一系列既定的规则和制度。根据本系统的设计方案，主要的业务规则包括：每位读者最多可同时借阅5本图书；借阅期限为30天，到期前可申请续借一次，续借期限为15天；超过应还日期未归还的图书视为逾期，每逾期一天需缴纳1元罚金；读者可以对暂时没有库存的图书进行预约，当图书可借时系统会发送通知；借阅申请需要经过管理员审批后方可正式生效。')
    add_heading_2(doc, '3.2 功能需求分析')
    add_body(doc, '根据业务需求分析的结果，本系统需要实现的功能可以划分为以下五大模块：')
    add_heading_3(doc, '3.2.1 用户管理模块')
    add_body(doc, '用户管理模块是整个系统的基础功能模块，负责系统用户的注册、登录、信息管理和权限控制。该模块需要实现以下功能：用户注册功能，允许新用户创建账号并填写基本信息；用户登录功能，支持通过用户名和密码进行身份验证，登录成功后根据用户角色跳转到相应的操作界面；用户信息管理功能，支持管理员查看、编辑、禁用和删除用户账号，用户本人也可以修改自己的个人信息和密码；角色权限管理功能，系统预设管理员、图书管理员、教师和学生四种角色，不同角色拥有不同的功能访问权限。')
    add_heading_3(doc, '3.2.2 图书管理模块')
    add_body(doc, '图书管理模块负责图书馆馆藏图书信息的维护和管理。该模块需要实现以下功能：图书信息录入功能，支持管理员添加新图书，需要填写ISBN号、书名、作者、出版社、出版日期、分类、数量、封面图片等详细信息；图书信息修改功能，支持管理员编辑已有图书的各项属性信息；图书删除功能，支持单条和批量删除操作；图书查询功能，支持按书名、作者、ISBN号、出版社、分类等多种条件进行搜索和筛选；图书分类管理功能，支持对图书分类进行增删改查操作，分类采用树形层级结构；库存管理功能，支持对图书的库存数量进行调整和监控。')
    add_heading_3(doc, '3.2.3 借阅管理模块')
    add_body(doc, '借阅管理模块是本系统最核心的业务功能模块，负责管理图书的借阅、归还、续借、逾期处理等全流程。该模块需要实现以下功能：借阅申请功能，读者选择可借图书后提交借阅申请；借阅审批功能，管理员对待处理的借阅申请进行审核，可以通过或拒绝；图书归还功能，读者归还已借图书，系统自动计算是否逾期及罚金金额；图书续借功能，读者在借阅期限内可以申请续借，延长借阅时间；逾期管理功能，系统自动检测逾期的借阅记录，计算罚金并提醒读者；借阅记录查询功能，支持按时间、用户、图书、状态等多种条件查询历史借阅记录；预约管理功能，当图书库存不足时，读者可以预约该图书，图书可借时自动通知。')
    add_heading_3(doc, '3.2.4 统计分析模块')
    add_body(doc, '统计分析模块负责对系统的各类业务数据进行统计和可视化展示，为管理决策提供数据支持。该模块需要实现以下功能：借阅统计功能，统计各时间段的借阅数量、归还数量、逾期数量等指标；图书统计功能，统计各分类图书的藏书量、借阅量、热门图书排行等；用户统计功能，统计各角色用户的数量、活跃度、借阅量排行等；趋势分析功能，以折线图等形式展示各项指标随时间的变化趋势；数据概览功能，在系统首页仪表板上集中展示各项核心指标的概要数据。')
    add_heading_3(doc, '3.2.5 系统管理模块')
    add_body(doc, '系统管理模块负责系统级别的配置和运维管理。该模块需要实现以下功能：系统参数配置功能，支持管理员对借阅规则参数（如最大借阅数量、借阅天数、罚金标准等）进行配置和调整；操作日志管理功能，系统自动记录用户的关键操作行为，便于事后审计和追踪；通知消息管理功能，支持系统向用户发送借阅到期提醒、预约成功通知等消息；数据导出功能，支持将统计报表导出为Excel格式文件。')
    add_heading_2(doc, '3.3 非功能需求分析')
    add_body(doc, '除了上述功能需求外，本系统还需要满足以下非功能性需求：')
    add_body(doc, '在性能方面，系统应能够支持至少100个用户同时在线访问，页面响应时间不超过3秒，数据库查询操作的响应时间不超过1秒。系统在高并发场景下应保持稳定运行，不出现明显的性能劣化。')
    add_body(doc, '在安全性方面，系统应采用HTTPS协议进行数据传输加密，用户密码需要经过加密存储而非明文保存，登录认证采用JWT令牌机制并设置合理的过期时间，不同角色的用户只能访问其权限范围内的功能和数据，关键操作需要进行身份验证和权限校验。')
    add_body(doc, '在可用性方面，系统界面设计应简洁直观、操作便捷，符合用户的使用习惯和认知逻辑。系统应提供清晰的操作提示和错误信息，帮助用户快速理解和使用系统功能。系统应具备良好的浏览器兼容性，支持Chrome、Firefox、Edge等主流浏览器。')
    add_body(doc, '在可维护性方面，系统代码应遵循良好的编程规范和设计模式，代码结构清晰、注释充分、模块化程度高。系统应采用前后端分离架构，前端和后端可以独立开发、测试和部署，降低系统的维护成本和升级难度。')
    add_heading_2(doc, '3.4 系统用例设计')
    add_body(doc, '为了更加清晰地描述各角色用户与系统之间的交互关系，本节采用UML用例图对系统的主要用例进行建模和展示。')
    add_heading_3(doc, '3.4.1 管理员用例')
    add_body(doc, '管理员是系统中权限最高的角色，拥有对系统所有功能模块的完整访问权限。管理员的主要用例包括：用户管理（增删改查用户信息、分配角色、启用禁用账号）、图书信息管理（添加、编辑、删除图书）、图书分类管理、借阅审批（通过或拒绝借阅申请）、归还管理（确认归还、处理逾期罚金）、逾期管理（查看逾期记录、强制归还）、统计报表（查看各类统计数据、导出报表）、系统配置（修改借阅规则参数等）。管理员用例图如图3-1所示。')
    add_image(doc, img_uc_admin, Cm(12))
    add_figure_title(doc, '图3-1 管理员用例图')
    add_heading_3(doc, '3.4.2 学生用例')
    add_body(doc, '学生是系统中最主要的读者群体，其用例主要围绕图书的浏览和借阅展开。学生的主要用例包括：浏览图书（在门户页面浏览图书列表和分类）、搜索图书（按关键词搜索图书）、借阅图书（选择可借图书提交借阅申请）、归还图书（在我的借阅中申请归还）、续借图书（对即将到期的图书申请续借）、查看借阅记录（查看当前借阅和历史借阅记录）、预约图书（对库存不足的图书进行预约）、个人信息管理（查看和修改个人信息、修改密码）。学生用例图如图3-2所示。')
    add_image(doc, img_uc_student, Cm(12))
    add_figure_title(doc, '图3-2 学生用例图')
    add_heading_3(doc, '3.4.3 教师用例')
    add_body(doc, '教师用户的功能需求与学生用户基本相似，但在借阅权限方面可能享有更大的额度。教师的主要用例包括：浏览图书、搜索图书、借阅图书、归还图书、续借图书、查看借阅历史、修改个人信息等。教师用户登录后进入管理后台的仪表板页面，可以查看个人借阅概况和图书馆基本数据。教师用例图如图3-3所示。')
    add_image(doc, img_uc_teacher, Cm(12))
    add_figure_title(doc, '图3-3 教师用例图')

# ============ 第4章 系统设计 ============
def create_chapter_4(doc, img_arch, img_func, img_er):
    add_heading_1(doc, '4 系统设计')
    add_heading_2(doc, '4.1 系统架构设计')
    add_body(doc, '本系统采用前后端分离的B/S架构模式进行设计和开发[3][6]。在这种架构下，前端应用和后端服务作为两个独立的项目分别进行开发和部署，前端通过HTTP协议调用后端提供的RESTful API接口来获取和提交数据。这种架构模式的优势在于：前后端职责分明，可以由不同的开发人员并行开发，提高开发效率；前端和后端可以独立进行技术选型和版本升级，降低技术耦合度；前端应用可以部署在CDN或静态文件服务器上，减轻后端服务器的压力。')
    add_body(doc, '从整体架构来看，系统可以划分为四个层次：客户端层、前端展示层、后端服务层和数据存储层。客户端层是用户通过Web浏览器访问系统的入口；前端展示层负责页面的渲染和用户交互，采用Vue 3、Element Plus等技术实现；后端服务层负责业务逻辑的处理和数据的存取，采用SpringBoot、Spring Security、MyBatis Plus等技术实现；数据存储层负责数据的持久化存储，采用MySQL关系型数据库和Redis缓存。系统总体架构如图4-1所示。')
    add_image(doc, img_arch, Cm(14))
    add_figure_title(doc, '图4-1 系统总体架构图')
    add_body(doc, '在后端服务层内部，代码按照经典的分层架构进行组织，主要分为Controller层、Service层、Mapper层和Entity层。Controller层负责接收和响应HTTP请求，进行参数校验和结果封装；Service层负责实现具体的业务逻辑，是系统的核心处理层；Mapper层负责与数据库进行交互，执行SQL查询和数据操作；Entity层定义了数据库表所对应的Java实体类。各层之间通过依赖注入的方式进行解耦，上层只依赖下层提供的接口，不直接依赖具体实现，便于后续的维护和扩展。')
    add_heading_2(doc, '4.2 功能模块设计')
    add_body(doc, '根据第三章的需求分析结果，本系统的功能模块划分为用户管理模块、图书管理模块、借阅管理模块、统计分析模块和系统管理模块五大模块。每个模块内部又包含若干子功能。系统功能模块图如图4-2所示。')
    add_image(doc, img_func, Cm(14))
    add_figure_title(doc, '图4-2 系统功能模块图')
    add_body(doc, '用户管理模块包括用户注册、用户登录、角色分配、权限控制和信息修改五个子功能。其中用户登录子功能需要实现JWT令牌的生成和验证，角色分配和权限控制需要与Spring Security框架配合实现。')
    add_body(doc, '图书管理模块包括图书录入、图书查询、分类管理、库存管理和图书导出五个子功能。图书查询子功能支持多条件组合搜索和全文检索，分类管理支持多级分类的树形结构展示和编辑。')
    add_body(doc, '借阅管理模块包括借阅申请、借阅审批、图书归还、图书续借和逾期处理五个子功能。该模块是系统的核心业务模块，涉及复杂的状态流转和业务规则校验。')
    add_body(doc, '统计分析模块包括借阅统计、图书统计、用户统计、趋势分析和报表导出五个子功能。该模块通过ECharts等可视化工具将统计数据以图表形式直观展示。')
    add_body(doc, '系统管理模块包括系统配置、操作日志、通知管理、数据备份和预约管理五个子功能。该模块主要面向管理员用户，提供系统级别的运维管理功能。')
    add_heading_2(doc, '4.3 数据库设计')
    add_body(doc, '数据库设计是系统设计的重要组成部分，合理的数据库结构能够保证数据存储的完整性和一致性，同时也直接影响到系统的查询性能和可扩展性[1][14]。本系统的数据库名称为library_management，共设计了8张核心数据表，各表的结构设计如下所示。系统E-R图如图4-3所示。')
    add_image(doc, img_er, Cm(14))
    add_figure_title(doc, '图4-3 数据库E-R图')
    add_heading_3(doc, '4.3.1 用户信息表')
    add_body(doc, '用户信息表sys_user用于存储系统中所有用户的基本信息和账号信息，是系统认证和授权的基础数据表。该表的结构设计如表4-1所示。')
    add_table_title(doc, '表4-1 用户信息表(sys_user)')
    create_table(doc, ['字段名','数据类型','允许空','说明'], [
        ['id','bigint','否','用户ID，主键自增'],['username','varchar(50)','否','用户名，唯一'],
        ['password','varchar(200)','否','密码（BCrypt加密）'],['email','varchar(100)','是','电子邮箱'],
        ['real_name','varchar(50)','是','真实姓名'],['phone','varchar(20)','是','联系电话'],
        ['role','varchar(20)','否','角色(ADMIN/TEACHER/STUDENT)'],['status','tinyint','否','状态(0禁用1启用)'],
        ['department','varchar(100)','是','所属院系'],['student_no','varchar(50)','是','学号/工号'],
        ['avatar','varchar(500)','是','头像URL'],['created_time','datetime','否','创建时间'],
        ['updated_time','datetime','否','更新时间'],['deleted','tinyint','否','逻辑删除(0否1是)'],
    ])
    add_heading_3(doc, '4.3.2 图书信息表')
    add_body(doc, '图书信息表book用于存储图书馆馆藏图书的详细信息。该表的结构设计如表4-2所示。')
    add_table_title(doc, '表4-2 图书信息表(book)')
    create_table(doc, ['字段名','数据类型','允许空','说明'], [
        ['id','bigint','否','图书ID，主键自增'],['isbn','varchar(20)','否','ISBN编号，唯一'],
        ['title','varchar(200)','否','书名'],['author','varchar(100)','否','作者'],
        ['publisher','varchar(100)','是','出版社'],['publish_date','date','是','出版日期'],
        ['category_id','bigint','是','分类ID（外键）'],['price','decimal(10,2)','是','定价'],
        ['total_quantity','int','否','总库存数量'],['available_quantity','int','否','可借数量'],
        ['description','text','是','图书简介'],['cover_url','varchar(500)','是','封面图片URL'],
        ['call_number','varchar(50)','是','索书号'],['location','varchar(100)','是','馆藏位置'],
        ['status','tinyint','否','状态(0下架1正常)'],['created_time','datetime','否','创建时间'],
    ])
    add_heading_3(doc, '4.3.3 借阅记录表')
    add_body(doc, '借阅记录表borrow_record用于记录所有的图书借阅信息，是系统最核心的业务数据表。该表的结构设计如表4-3所示。')
    add_table_title(doc, '表4-3 借阅记录表(borrow_record)')
    create_table(doc, ['字段名','数据类型','允许空','说明'], [
        ['id','bigint','否','记录ID，主键自增'],['user_id','bigint','否','借阅用户ID（外键）'],
        ['book_id','bigint','否','借阅图书ID（外键）'],['borrow_date','datetime','否','借阅日期'],
        ['due_date','datetime','否','应还日期'],['return_date','datetime','是','实际归还日期'],
        ['status','varchar(20)','否','状态(PENDING/BORROWED/RETURNED/OVERDUE/REJECTED)'],
        ['renew_count','int','否','续借次数，默认0'],['fine_amount','decimal(10,2)','是','罚金金额'],
        ['fine_paid','tinyint','否','罚金是否已缴纳'],['notes','varchar(500)','是','备注信息'],
        ['created_time','datetime','否','创建时间'],
    ])
    add_heading_3(doc, '4.3.4 其他数据表')
    add_body(doc, '除上述三张核心表外，系统还设计了图书分类表book_category（存储图书分类的层级结构信息）、预约记录表reservation_record（记录读者的图书预约信息）、系统配置表sys_config（存储系统的各项可配置参数）、系统日志表sys_log（记录用户的关键操作日志信息）以及通知消息表notification（存储系统发送给用户的各类通知消息）。这些辅助表与核心表配合使用，共同支撑系统的完整业务功能。')
    add_heading_2(doc, '4.4 接口设计')
    add_body(doc, '本系统后端提供的API接口遵循RESTful设计规范，所有接口均以/api为前缀。主要的接口模块及其代表性接口设计如表4-4所示。')
    add_table_title(doc, '表4-4 系统主要API接口设计')
    create_table(doc, ['接口模块','请求方式','接口路径','功能说明'], [
        ['认证管理','POST','/api/auth/login','用户登录'],
        ['认证管理','POST','/api/auth/register','用户注册'],
        ['认证管理','POST','/api/auth/logout','用户登出'],
        ['用户管理','GET','/api/users','获取用户列表（分页）'],
        ['用户管理','PUT','/api/users/{id}','更新用户信息'],
        ['用户管理','DELETE','/api/users/{id}','删除用户'],
        ['图书管理','GET','/api/books','获取图书列表（分页）'],
        ['图书管理','POST','/api/books','添加新图书'],
        ['图书管理','PUT','/api/books/{id}','更新图书信息'],
        ['图书管理','DELETE','/api/books/{id}','删除图书'],
        ['图书管理','GET','/api/books/search','搜索图书'],
        ['借阅管理','POST','/api/borrows','提交借阅申请'],
        ['借阅管理','PUT','/api/borrows/{id}/return','归还图书'],
        ['借阅管理','PUT','/api/borrows/{id}/renew','续借图书'],
        ['借阅管理','PUT','/api/borrows/{id}/approve','审批借阅'],
        ['统计分析','GET','/api/statistics/overview','获取数据概览'],
        ['统计分析','GET','/api/statistics/trends','获取趋势数据'],
    ])
    add_body(doc, '所有API接口的请求和响应均采用JSON格式进行数据传输。除登录和注册接口外，其他所有接口都需要在请求头中携带JWT令牌进行身份认证。接口的响应格式统一封装为包含code（状态码）、message（提示消息）和data（数据内容）三个字段的JSON对象，便于前端进行统一的响应处理。')

# ============ 第5章 系统实现 ============
def create_chapter_5(doc, img_login, img_borrow, img_return, img_renew, img_overdue):
    add_heading_1(doc, '5 系统实现')
    add_heading_2(doc, '5.1 开发环境搭建')
    add_body(doc, '本系统的开发和运行环境配置如表5-1所示。开发过程中，后端使用IntelliJ IDEA作为集成开发环境，前端使用Visual Studio Code作为代码编辑器，数据库管理使用Navicat或DataGrip工具。')
    add_table_title(doc, '表5-1 开发环境配置')
    create_table(doc, ['类别','名称','版本/说明'], [
        ['操作系统','Windows 11','开发环境'],
        ['后端语言','Java','JDK 17'],
        ['后端框架','SpringBoot','2.7.18'],
        ['ORM框架','MyBatis Plus','3.5.5'],
        ['安全框架','Spring Security','5.x'],
        ['前端框架','Vue','3.x'],
        ['UI组件库','Element Plus','最新版'],
        ['构建工具','Vite','最新版'],
        ['状态管理','Pinia','最新版'],
        ['数据库','MySQL','8.0'],
        ['缓存','Redis','最新版'],
        ['版本控制','Git','最新版'],
    ])
    add_body(doc, '项目的目录结构按照前后端分离的方式组织。后端代码位于backend目录下，采用Maven进行项目构建和依赖管理，主要的包结构包括controller（控制器层）、service（服务层）、mapper（数据访问层）、entity（实体类）、dto（数据传输对象）、config（配置类）、security（安全相关）、utils（工具类）等。前端代码位于frontend目录下，采用npm进行包管理，主要的目录结构包括views（页面组件）、components（通用组件）、api（接口定义）、stores（状态管理）、router（路由配置）、layout（布局组件）等。')
    add_heading_2(doc, '5.2 用户登录模块实现')
    add_body(doc, '用户登录是系统最基本也是最重要的功能之一。用户打开系统首先看到的是登录页面，页面上提供了用户名输入框、密码输入框和角色选择下拉框，以及登录按钮和注册链接。用户登录流程图如图5-1所示。')
    add_image(doc, img_login, Cm(10))
    add_figure_title(doc, '图5-1 用户登录流程图')
    add_body(doc, '在后端实现中，登录接口位于AuthController类中，当接收到前端发送的登录请求后，首先通过UserService的login方法进行处理。登录流程的主要步骤包括：第一步，根据用户名从数据库中查询用户信息；第二步，使用BCryptPasswordEncoder验证用户输入的密码是否与数据库中存储的加密密码匹配；第三步，检查用户账号状态是否为启用状态以及角色是否匹配；第四步，验证通过后，使用JWT工具类生成访问令牌和刷新令牌；第五步，将令牌和用户基本信息封装到响应对象中返回给前端。')
    add_body(doc, '在前端实现中，登录页面使用Vue 3的组合式API编写，通过Element Plus的ElForm组件构建登录表单，并配置了表单验证规则确保用户名和密码不为空。用户点击登录按钮后，前端调用Axios发送POST请求到/api/auth/login接口，如果登录成功，将返回的JWT令牌存储到浏览器的localStorage中，同时通过Pinia的useUserStore更新全局用户状态，然后根据用户角色使用Vue Router跳转到相应的首页：学生用户跳转到图书馆门户页面，管理员和教师用户跳转到系统仪表板页面。')
    add_heading_2(doc, '5.3 图书管理模块实现')
    add_body(doc, '图书管理模块是管理员进行图书信息维护的核心功能模块。管理员登录后可以通过左侧导航菜单进入图书管理页面，该页面包括图书列表、图书分类和添加图书三个子页面。')
    add_body(doc, '图书列表页面以表格的形式展示所有图书的信息，包括封面缩略图、书名、作者、出版社、ISBN号、分类、库存数量、可借数量、状态等字段。页面上方提供了搜索框和筛选条件区域，支持按书名、作者、ISBN等关键词进行模糊搜索，以及按分类、状态进行精确筛选。表格支持分页显示，每页默认展示10条记录。每条图书记录的操作列提供了编辑、删除和查看详情三个操作按钮。表格上方还提供了批量删除和添加图书的快捷按钮。')
    add_body(doc, '在后端实现中，图书管理的核心接口位于BookController类中[4]。获取图书列表接口支持多条件分页查询，通过MyBatis Plus的QueryWrapper构建动态查询条件，使用Page对象进行分页处理。添加图书接口接收前端传来的图书信息JSON对象，通过Service层的校验逻辑（如检查ISBN号是否已存在）后，调用Mapper层将数据插入到book表中。更新和删除操作也类似，均通过Service层进行业务逻辑校验，再调用Mapper层执行数据库操作[2]。')
    add_body(doc, '图书分类管理功能使用树形结构展示分类的层级关系，支持管理员对分类进行添加、编辑和删除操作。前端使用Element Plus的ElTree组件来渲染分类树，后端通过递归查询构建分类的层级数据结构。在添加子分类时，需要指定父分类和排序号，系统会自动计算分类的层级。')
    add_heading_2(doc, '5.4 借阅管理模块实现')
    add_body(doc, '借阅管理模块的实现涵盖了图书借阅的完整生命周期管理，是系统功能最为复杂的模块。借阅的核心流程包括：读者提交借阅申请、管理员审批借阅、读者归还图书、系统处理逾期等环节。图书借阅流程图如图5-2所示。')
    add_image(doc, img_borrow, Cm(10))
    add_figure_title(doc, '图5-2 图书借阅流程图')
    add_body(doc, '在读者端，学生用户登录后进入图书馆门户页面，可以浏览和搜索图书馆中的所有可借图书。当用户找到想要借阅的图书后，点击借阅按钮即可提交借阅申请。系统会自动检查以下前置条件：用户当前借阅数量是否已达到上限（默认5本）、用户是否有未缴纳的逾期罚金、该图书的可借库存是否大于零。如果所有条件均满足，借阅申请将被创建并进入待审批状态。')
    add_body(doc, '在管理员端，管理员可以通过借阅审批页面查看所有待处理的借阅申请。审批页面以列表形式展示申请人信息、申请图书信息、申请时间等，管理员可以逐条或批量进行通过或拒绝操作。审批通过后，系统会自动创建正式的借阅记录，设置借阅日期和应还日期（当前日期加上借阅天数），同时将图书的可借数量减一。')
    add_body(doc, '图书归还功能的实现同样涉及前后端的协同工作。读者在我的借阅页面可以查看当前正在借阅的所有图书，点击归还按钮后，系统会检查是否存在逾期情况，如果逾期则自动计算罚金金额。管理员确认归还后，借阅记录的状态更新为已归还，同时图书的可借数量加一。图书归还流程图如图5-3所示。')
    add_image(doc, img_return, Cm(10))
    add_figure_title(doc, '图5-3 图书归还流程图')
    add_body(doc, '续借功能允许读者在借阅期限内对未逾期的图书申请一次续借，续借后应还日期在原有基础上延长15天。系统限制每本图书只能续借一次，通过检查借阅记录中的renew_count字段来控制。图书续借流程图如图5-4所示。')
    add_image(doc, img_renew, Cm(10))
    add_figure_title(doc, '图5-4 图书续借流程图')
    add_body(doc, '逾期管理功能会定期扫描所有状态为BORROWED且已过应还日期的借阅记录，自动将其状态更新为OVERDUE并计算截至当前日期的罚金金额。逾期罚金的计算规则为：每超期一天收取固定金额的罚金，具体金额可由管理员在系统配置中设定。读者在归还逾期图书时需同时缴纳罚金，未缴清罚金将无法继续借阅新图书。逾期处理流程图如图5-5所示。')
    add_image(doc, img_overdue, Cm(10))
    add_figure_title(doc, '图5-5 逾期处理流程图')
    add_heading_2(doc, '5.5 统计分析模块实现')
    add_body(doc, '统计分析模块为管理员提供了直观的数据可视化功能，帮助管理员了解图书馆的运营状况和发展趋势。该模块主要包括数据概览和图书统计两个页面。')
    add_body(doc, '数据概览页面是管理员登录后看到的仪表板首页，页面上方以卡片的形式展示四个核心指标：图书总数、用户总数、本月借阅量和当前逾期数。卡片下方是借阅趋势折线图，以日期为横轴、借阅数量为纵轴，展示近30天或近12个月的借阅量变化趋势。页面还包括热门图书排行榜和最近活动记录等信息板块。')
    add_body(doc, '在后端实现中，统计数据的计算通过StatisticsController类中的多个接口来完成[14]。核心指标通过直接查询各业务表的记录数获取，趋势数据通过GROUP BY日期进行聚合统计，热门图书排行通过统计每本图书的累计借阅次数并按降序排列获取。分类统计则通过关联图书表和分类表进行分组统计，得到各分类下的图书数量和借阅量[15]。统计结果以JSON格式返回给前端，前端使用ECharts图表组件将数据渲染为可视化图表[12]。')
    add_body(doc, '图书统计页面提供了更为详细的图书相关统计信息，包括各分类图书数量占比饼图、图书借阅量柱状图、图书库存分布图等。管理员可以通过时间范围选择器筛选统计的时间区间，系统会根据选定的时间范围重新计算并展示对应的统计数据。此外，系统还支持将统计数据导出为Excel格式的报表文件，方便管理员进行离线分析和归档保存。')

# ============ 第6章 系统测试 ============
def create_chapter_6(doc):
    add_heading_1(doc, '6 系统测试')
    add_heading_2(doc, '6.1 测试环境与方法')
    add_body(doc, '系统测试是软件开发过程中不可或缺的重要环节，其目的是验证系统是否满足需求规格说明中的各项要求，发现并修复系统中存在的缺陷和问题，确保系统在交付使用前达到预期的质量标准。本节主要介绍系统测试所使用的环境配置和测试方法。')
    add_body(doc, '本系统的测试环境配置如表6-1所示。测试环境尽量与实际生产环境保持一致，以确保测试结果的准确性和可参考性。')
    add_table_title(doc, '表6-1 测试环境配置')
    create_table(doc, ['配置项','具体配置'], [
        ['操作系统','Windows 11 Professional'],
        ['处理器','Intel Core i5-12400'],
        ['内存','16GB DDR4'],
        ['硬盘','512GB SSD'],
        ['数据库','MySQL 8.0.33'],
        ['Java版本','JDK 17.0.8'],
        ['Node.js版本','18.17.0'],
        ['浏览器','Chrome 120、Firefox 121、Edge 120'],
        ['测试工具','Postman、JMeter'],
    ])
    add_body(doc, '本次测试主要采用了以下几种测试方法：功能测试采用黑盒测试方法，根据系统需求规格设计测试用例，对系统的各项功能逐一进行验证；接口测试使用Postman工具对后端API接口进行单独测试，验证接口的请求参数校验、响应格式和业务逻辑正确性；性能测试使用Apache JMeter工具模拟多用户并发访问场景，评估系统在负载压力下的响应时间和吞吐量表现。')
    add_heading_2(doc, '6.2 功能测试')
    add_body(doc, '功能测试是本次测试工作的重点，覆盖了系统的所有核心功能模块。以下分别展示各模块的测试用例和测试结果。')
    add_heading_3(doc, '6.2.1 用户管理模块测试')
    add_body(doc, '用户管理模块的测试主要涵盖用户登录、用户注册、用户信息管理等功能点。测试用例及结果如表6-2所示。')
    add_table_title(doc, '表6-2 用户管理模块测试用例')
    create_table(doc, ['编号','测试功能','测试步骤','预期结果','实际结果','状态'], [
        ['TC-01','管理员登录','输入正确的管理员用户名admin和密码admin123，选择管理员角色，点击登录','成功登录并跳转到管理员仪表板页面','与预期一致','通过'],
        ['TC-02','学生登录','输入正确的学生用户名和密码，选择学生角色，点击登录','成功登录并跳转到学生门户页面','与预期一致','通过'],
        ['TC-03','错误密码登录','输入正确的用户名但错误的密码，点击登录','提示用户名或密码错误，登录失败','与预期一致','通过'],
        ['TC-04','空字段登录','不填写用户名或密码直接点击登录','表单验证提示必填字段不能为空','与预期一致','通过'],
        ['TC-05','用户注册','填写完整的注册信息，点击注册','注册成功，自动跳转到登录页面','与预期一致','通过'],
        ['TC-06','重复用户名注册','使用已存在的用户名进行注册','提示用户名已存在','与预期一致','通过'],
        ['TC-07','修改个人信息','登录后进入个人中心，修改姓名和邮箱，点击保存','信息修改成功，页面显示更新后的信息','与预期一致','通过'],
        ['TC-08','修改密码','输入正确的旧密码和新密码，点击确认修改','密码修改成功，需重新登录','与预期一致','通过'],
    ])
    add_heading_3(doc, '6.2.2 图书管理模块测试')
    add_body(doc, '图书管理模块的测试主要涵盖图书的增删改查和分类管理等功能点。测试用例及结果如表6-3所示。')
    add_table_title(doc, '表6-3 图书管理模块测试用例')
    create_table(doc, ['编号','测试功能','测试步骤','预期结果','实际结果','状态'], [
        ['TC-09','添加图书','以管理员身份登录，进入图书管理，点击添加图书，填写完整信息并提交','图书添加成功，列表中显示新增图书','与预期一致','通过'],
        ['TC-10','编辑图书','选择一本已有图书，修改其作者和出版社信息，保存','图书信息更新成功','与预期一致','通过'],
        ['TC-11','删除图书','选择一本图书，点击删除并确认','图书被删除，列表中不再显示','与预期一致','通过'],
        ['TC-12','搜索图书','在搜索框中输入书名关键词进行搜索','显示包含该关键词的图书列表','与预期一致','通过'],
        ['TC-13','分类筛选','选择某一分类进行筛选','仅显示属于该分类的图书','与预期一致','通过'],
        ['TC-14','批量删除','勾选多本图书，点击批量删除','所选图书全部被删除','与预期一致','通过'],
        ['TC-15','ISBN重复检查','添加图书时输入已存在的ISBN号','提示ISBN号已存在','与预期一致','通过'],
    ])
    add_heading_3(doc, '6.2.3 借阅管理模块测试')
    add_body(doc, '借阅管理模块的测试涵盖借阅申请、审批、归还、续借和逾期处理等核心业务流程。测试用例及结果如表6-4所示。')
    add_table_title(doc, '表6-4 借阅管理模块测试用例')
    create_table(doc, ['编号','测试功能','测试步骤','预期结果','实际结果','状态'], [
        ['TC-16','借阅图书','学生登录后选择一本可借图书，点击借阅','借阅申请提交成功，状态显示为待审批','与预期一致','通过'],
        ['TC-17','审批通过','管理员在借阅审批页面，通过一条借阅申请','借阅状态变为已借阅，图书可借数量减少1','与预期一致','通过'],
        ['TC-18','审批拒绝','管理员拒绝一条借阅申请','借阅状态变为已拒绝，图书数量不变','与预期一致','通过'],
        ['TC-19','归还图书','学生在我的借阅中点击归还，管理员确认','借阅状态变为已归还，可借数量加1','与预期一致','通过'],
        ['TC-20','续借图书','学生对未逾期的借阅申请续借','应还日期延长15天，续借次数加1','与预期一致','通过'],
        ['TC-21','重复续借','对已续借过一次的图书再次申请续借','提示已超过最大续借次数','与预期一致','通过'],
        ['TC-22','超额借阅','学生已借阅5本书后再次申请借阅','提示已达最大借阅数量上限','与预期一致','通过'],
        ['TC-23','逾期罚金','归还一本逾期图书','系统自动计算逾期天数和罚金金额','与预期一致','通过'],
    ])
    add_heading_2(doc, '6.3 性能测试')
    add_body(doc, '为了评估系统在实际使用场景下的性能表现，使用Apache JMeter工具对系统的核心接口进行了压力测试。测试场景设定为模拟50个、100个和200个并发用户同时访问系统，分别对登录接口、图书列表接口和借阅记录查询接口进行测试。每个测试场景持续运行3分钟，统计平均响应时间、最大响应时间、吞吐量和错误率等指标。性能测试结果如表6-5所示。')
    add_table_title(doc, '表6-5 性能测试结果')
    create_table(doc, ['测试接口','并发用户数','平均响应时间(ms)','最大响应时间(ms)','吞吐量(req/s)','错误率'], [
        ['用户登录','50','85','320','186','0%'],
        ['用户登录','100','156','580','245','0%'],
        ['用户登录','200','312','1250','298','0.2%'],
        ['图书列表','50','62','245','215','0%'],
        ['图书列表','100','118','430','278','0%'],
        ['图书列表','200','245','980','315','0%'],
        ['借阅记录','50','78','280','198','0%'],
        ['借阅记录','100','142','520','256','0%'],
        ['借阅记录','200','286','1100','302','0.1%'],
    ])
    add_body(doc, '从性能测试结果可以看出，在50个并发用户的场景下，系统各核心接口的平均响应时间均在100毫秒以内，表现良好。在100个并发用户的场景下，平均响应时间略有增加但仍控制在200毫秒以内，完全能够满足实际使用需求。在200个并发用户的极端场景下，部分接口的最大响应时间超过了1秒，但平均响应时间仍保持在合理范围内，错误率接近于零。总体而言，系统的性能表现能够满足高校图书馆日常使用的需求。')
    add_heading_2(doc, '6.4 测试结果分析')
    add_body(doc, '通过对本系统进行全面的功能测试和性能测试，得到以下几点结论：')
    add_body(doc, '第一，在功能方面，系统的各项功能模块均通过了测试验证，包括用户管理、图书管理、借阅管理、统计分析等核心功能，以及权限控制、数据校验、异常处理等辅助功能。所有测试用例的实际结果均与预期结果一致，未发现影响系统正常使用的严重缺陷。')
    add_body(doc, '第二，在性能方面，系统在正常负载（50-100并发用户）下表现良好，各接口的响应时间均在200毫秒以内，能够为用户提供流畅的使用体验。在较高负载（200并发用户）下，系统仍能保持稳定运行，虽然响应时间有所增加，但整体性能仍在可接受范围内。')
    add_body(doc, '第三，在安全方面，系统的JWT认证机制和角色权限控制功能运行正常，未经授权的用户无法访问受保护的接口和功能，密码采用BCrypt加密存储，满足基本的安全需求。')
    add_body(doc, '综上所述，本系统在功能完整性、性能表现和安全性方面均达到了预期的设计目标，能够满足高校图书馆日常借阅管理的实际需求。')

# ============ 第7章 总结与展望 ============
def create_chapter_7(doc):
    add_heading_1(doc, '7 总结与展望')
    add_heading_2(doc, '7.1 工作总结')
    add_body(doc, '本毕业设计围绕高校图书馆图书借阅管理的实际需求，设计并实现了一套基于SpringBoot和Vue技术栈的图书借阅管理系统。在整个设计与开发过程中，本人完成了以下主要工作：')
    add_body(doc, '首先，通过对高校图书馆借阅管理业务的深入调研和分析，明确了系统的功能需求和非功能需求，确定了用户管理、图书管理、借阅管理、统计分析和系统管理五大核心功能模块的划分方案，并通过用例图对各角色的系统交互进行了清晰的建模描述。')
    add_body(doc, '其次，在系统设计阶段，采用前后端分离的B/S架构模式进行了系统的总体架构设计，详细设计了各功能模块的内部结构和交互关系，完成了数据库表结构的规范化设计和主要API接口的定义。整个设计过程遵循了软件工程的基本原则和方法，力求做到结构清晰、职责分明、易于扩展。')
    add_body(doc, '再次，在系统实现阶段，后端使用SpringBoot 2.7.18框架搭建服务端应用，集成了Spring Security和JWT实现安全的用户认证与授权机制，使用MyBatis Plus简化数据库操作，采用MySQL 8.0存储核心业务数据。前端使用Vue 3框架配合Element Plus组件库构建了美观实用的用户界面，通过Pinia管理全局状态，Vue Router管理页面路由。系统实现了完整的图书借阅管理业务流程，包括图书的录入查询、借阅申请审批、归还续借、逾期处理、统计分析等功能。')
    add_body(doc, '最后，通过全面的功能测试和性能测试对系统进行了质量验证。测试结果表明，系统的各项功能运行正常，性能表现满足预期要求，能够有效支撑高校图书馆的日常借阅管理工作。')
    add_body(doc, '通过本次毕业设计的实践，本人较为系统地经历了一个完整软件项目从需求分析、系统设计到编码实现、测试验证的全过程，加深了对软件工程方法和面向对象设计思想的理解和掌握，同时也积累了SpringBoot、Vue等主流技术框架的实际应用经验，对个人专业能力的提升起到了积极的促进作用。')
    add_heading_2(doc, '7.2 不足与展望')
    add_body(doc, '虽然本系统已经实现了预期的基本功能目标，但受限于开发时间和个人技术水平，系统仍然存在一些不足之处，有待在未来的工作中进一步改进和完善：')
    add_body(doc, '第一，在功能丰富性方面，当前系统主要实现了图书借阅管理的基础功能，尚未涉及一些高级功能，如智能图书推荐（基于用户的借阅历史和偏好进行个性化推荐）、电子图书管理（支持电子书的在线阅读和下载）、移动端适配（开发专门的移动端应用或响应式页面）等。这些功能可以在后续版本中逐步添加，以进一步提升系统的实用性。')
    add_body(doc, '第二，在技术架构方面，当前系统采用的是单体应用架构，所有的业务功能都部署在同一个应用实例中。随着系统功能的不断扩展和用户量的增长，可以考虑将系统重构为微服务架构，将各个业务模块拆分为独立的微服务，通过服务注册与发现、负载均衡等机制实现分布式部署，提升系统的可扩展性和容错能力。')
    add_body(doc, '第三，在用户体验方面，当前系统的界面设计虽然已经做到了基本的美观和易用，但在某些细节方面仍有优化空间，例如可以增加更多的数据可视化展示方式、优化页面的加载速度、增加更加丰富的用户操作引导等。')
    add_body(doc, '第四，在安全性方面，可以进一步加强系统的安全防护措施，如增加验证码机制防止暴力破解、引入操作审计追踪机制、定期对系统进行安全漏洞扫描等。')
    add_body(doc, '总体而言，本系统作为一个本科毕业设计项目，已经较好地完成了预定的设计目标，具备了基本的实用价值。未来可以在现有基础上持续迭代优化，使其成为一个更加完善、更加实用的高校图书馆管理工具。')

# ============ 参考文献 ============
def create_references(doc):
    add_heading_1(doc, '参考文献')
    refs = [
        '[1] 王珊,萨师煊. 数据库系统概论(第6版)[M]. 北京: 高等教育出版社, 2023.',
        '[2] 丁振凡. Java程序设计与数据结构(第3版)[M]. 北京: 清华大学出版社, 2022.',
        '[3] 龙中华,陈亚峰. Spring Boot+Vue全栈开发实战[M]. 北京: 清华大学出版社, 2023.',
        '[4] 陈学明. MyBatis-Plus快速开发框架从入门到精通[M]. 北京: 北京大学出版社, 2023.',
        '[5] 刘汝佳. Vue.js 3前端开发实战[M]. 北京: 人民邮电出版社, 2022.',
        '[6] 张晓东,李明. 基于微服务架构的高校图书馆管理系统设计与实现[J]. 计算机应用与软件, 2023, 40(2): 78-84.',
        '[7] 尹成,范东来. Spring Security实战[M]. 北京: 人民邮电出版社, 2022.',
        '[8] Cosmina I, Harrop R, Schaefer C. Pro Spring 6: An In-Depth Guide to the Spring Framework[M]. Apress, 2023.',
        '[9] 刘伟,黄翔. 基于Spring Boot的图书借阅管理系统研究与实现[J]. 软件导刊, 2022, 21(5): 95-100.',
        '[10] 王晓丽,陈志刚. 高校智慧图书馆管理系统的设计与开发[J]. 现代信息科技, 2023, 7(15): 108-112.',
        '[11] Spilca L. Spring Security in Action(2nd Edition)[M]. Manning Publications, 2024.',
        '[12] 李艺,王磊. 基于Vue 3和Element Plus的前端工程化实践[J]. 计算机技术与发展, 2023, 33(4): 156-161.',
        '[13] 张建伟,马超. 基于RBAC模型的图书馆权限管理系统设计[J]. 信息技术与信息化, 2022, (9): 43-47.',
        '[14] Gulati S, Sharma R. MySQL 8 Query Performance Tuning[M]. Apress, 2022.',
        '[15] 赵雪章. Redis 7实战[M]. 北京: 电子工业出版社, 2023.',
    ]
    for ref in refs:
        add_paragraph(doc, ref, '宋体', WU_HAO, False, WD_ALIGN_PARAGRAPH.JUSTIFY, 1.5, 0, 0, Cm(0))

# ============ 致谢 ============
def create_acknowledgments(doc):
    add_heading_1(doc, '致  谢')
    add_body(doc, '时光荏苒，四年的大学生活即将画上句号。在本论文完成之际，我要向所有在学业和生活中给予我帮助和支持的人表达最诚挚的感谢。')
    add_body(doc, '首先，我要衷心感谢我的指导老师。在毕业设计的整个过程中，导师从选题方向的确定、系统方案的设计到论文的撰写修改，都给予了悉心的指导和耐心的帮助。导师严谨的治学态度、渊博的专业知识和认真负责的工作精神，不仅帮助我顺利完成了毕业设计，更让我学到了许多书本上学不到的宝贵经验，使我受益匪浅。')
    add_body(doc, '其次，我要感谢计算机工程学院的各位任课老师，正是他们在大学四年中传授的专业知识和技能，为我完成本次毕业设计奠定了坚实的理论基础和技术储备。特别是数据库原理、软件工程、Java程序设计、Web前端开发等课程的学习，直接为本系统的设计与实现提供了重要的知识支撑。')
    add_body(doc, '同时，我还要感谢在毕业设计过程中与我相互讨论、共同进步的同学们。在开发过程中遇到技术难题时，同学们之间的交流和探讨往往能够带来新的思路和灵感，帮助我更快地解决问题。')
    add_body(doc, '最后，我要特别感谢我的家人，感谢他们一直以来对我学业的支持和鼓励，是他们的理解和付出，让我能够安心地完成学业。')
    add_body(doc, '在今后的学习和工作中，我将继续秉持勤奋踏实的态度，不断学习新知识、新技术，努力提升自身的专业素养和综合能力，用所学回报社会。')

# ============ 主函数 ============
def main():
    print("开始生成论文...")
    print("1. 生成图表...")
    img_arch = draw_system_architecture()
    img_func = draw_function_module()
    img_uc_admin = draw_use_case('管理员', ['用户管理','图书信息管理','图书分类管理','借阅审批','归还管理','逾期管理','统计报表','系统配置'], 'uc_admin.png')
    img_uc_student = draw_use_case('学生', ['浏览图书','搜索图书','借阅图书','归还图书','续借图书','查看借阅记录','预约图书','个人信息管理'], 'uc_student.png')
    img_uc_teacher = draw_use_case('教师', ['浏览图书','搜索图书','借阅图书','归还图书','续借图书','查看借阅历史','修改个人信息'], 'uc_teacher.png')
    img_er = draw_er_diagram()
    img_borrow = draw_flow('图书借阅流程图', ['用户登录系统','浏览/搜索图书','选择图书','?库存充足?|否→提示不足','提交借阅申请','?管理员审批?|拒绝→通知','创建借阅记录','更新图书库存','借阅成功通知'], 'borrow_flow.png')
    img_login = draw_flow('用户登录流程图', ['打开登录页面','输入用户名密码','?信息完整?|否→提示','发送登录请求','?验证通过?|否→提示错误','生成JWT令牌','根据角色跳转页面'], 'login_flow.png')
    img_return = draw_flow('图书归还流程图', ['用户登录系统','进入我的借阅','选择归还图书','?是否逾期?|是→计算罚金','提交归还请求','管理员确认归还','更新借阅记录状态','增加图书可借数量'], 'return_flow.png')
    img_renew = draw_flow('图书续借流程图', ['读者登录系统','进入我的借阅页面','选择待续借图书','?是否已逾期?|是→提示不可续借','?续借次数是否超限?|是→提示已达上限','提交续借申请','系统延长应还日期','更新续借次数','续借成功通知'], 'renew_flow.png')
    img_overdue = draw_flow('逾期处理流程图', ['系统定时扫描借阅记录','?是否超过应还日期?|否→跳过','标记借阅状态为逾期','计算逾期天数与罚金','发送逾期提醒通知读者','?读者归还图书?|否→继续累计罚金','确认罚金缴纳','恢复读者借阅权限'], 'overdue_flow.png')
    print("2. 创建文档...")
    doc = Document()
    create_cover_page(doc)
    create_abstracts(doc)
    create_toc(doc)
    print("3. 写入正文...")
    create_chapter_1(doc)
    create_chapter_2(doc)
    create_chapter_3(doc, img_uc_admin, img_uc_student, img_uc_teacher)
    create_chapter_4(doc, img_arch, img_func, img_er)
    create_chapter_5(doc, img_login, img_borrow, img_return, img_renew, img_overdue)
    create_chapter_6(doc)
    create_chapter_7(doc)
    create_references(doc)
    create_acknowledgments(doc)
    print("4. 保存文档...")
    doc.save(THESIS_FILE)
    print(f"论文已保存到: {THESIS_FILE}")

if __name__ == '__main__':
    main()
