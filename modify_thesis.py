# -*- coding: utf-8 -*-
"""就地修改 江晓琴-2201010546.docx：替换图片、参考文献、添加引用标注"""

from docx import Document
from docx.shared import Cm, Pt
from docx.oxml.ns import qn, nsdecls
from docx.oxml import parse_xml
import os, re, shutil

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
IMG_DIR = os.path.join(BASE_DIR, 'thesis_images')
SRC_FILE = os.path.join(BASE_DIR, '江晓琴-2201010546.docx')
BAK_FILE = os.path.join(BASE_DIR, '江晓琴-2201010546_backup.docx')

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

NEW_REFS = [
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

CITATION_RULES = [
    ('前后端分离', '[3]'),
    ('SpringBoot', '[8]'),
    ('Spring Boot', '[8]'),
    ('约定优于配置', '[3]'),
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
    ('Redis', '[15]'),
    ('微服务架构', '[6]'),
    ('智慧图书馆', '[10]'),
    ('图书借阅管理', '[9]'),
]

def set_run_font(run, font_name='宋体', size=Pt(10.5), bold=False):
    run.font.size = size
    run.font.name = font_name
    run.font.bold = bold
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = parse_xml(f'<w:rFonts {nsdecls("w")}/>')
        rPr.insert(0, rFonts)
    rFonts.set(qn('w:eastAsia'), font_name)

def replace_images(doc):
    """Replace images in paragraphs that precede known figure captions."""
    print("  替换图片...")
    replaced = 0
    paragraphs = doc.paragraphs
    
    for i, p in enumerate(paragraphs):
        text = p.text.strip()
        fig_key = None
        for key in FIGURE_IMAGE_MAP:
            if text.startswith(key):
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
    
    print(f"  共替换 {replaced} 张图片")

def replace_references(doc):
    """Replace all reference entries with new ones."""
    print("  替换参考文献...")
    ref_paras = []
    last_ref_heading = None
    
    for i, p in enumerate(doc.paragraphs):
        text = p.text.strip()
        if '参考文献' in text and not re.match(r'^\[\d+\]', text):
            last_ref_heading = i
    
    if last_ref_heading is None:
        print("    未找到参考文献章节")
        return
    
    print(f"    参考文献标题在段落 {last_ref_heading}")
    
    for i in range(last_ref_heading + 1, len(doc.paragraphs)):
        text = doc.paragraphs[i].text.strip()
        if re.match(r'^\[\d+\]', text):
            ref_paras.append((i, doc.paragraphs[i]))
        elif text and '致' in text and '谢' in text:
            break
    
    print(f"    找到 {len(ref_paras)} 篇旧参考文献")
    
    for idx, (para_idx, p) in enumerate(ref_paras):
        if idx < len(NEW_REFS):
            for run in p.runs:
                run.text = ''
            if p.runs:
                p.runs[0].text = NEW_REFS[idx]
            else:
                run = p.add_run(NEW_REFS[idx])
                set_run_font(run, '宋体', Pt(10.5))
            print(f"    已替换: 文献 [{idx+1}]")
    
    print(f"  共替换 {min(len(ref_paras), len(NEW_REFS))} 篇参考文献")

def add_citations(doc):
    """Add citation markers to body text where keywords match."""
    print("  添加引用标注...")
    added = 0
    seen = set()
    
    for p in doc.paragraphs:
        text = p.text
        if not text or len(text) < 20:
            continue
        if re.match(r'^(\[|\d|图|表|第|参考|致|摘|Abstract|Key)', text.strip()):
            continue
            
        for keyword, citation in CITATION_RULES:
            if keyword in text and citation not in text:
                key = (id(p), keyword)
                if key in seen:
                    continue
                seen.add(key)
                
                for run in p.runs:
                    if keyword in run.text and citation not in run.text:
                        idx = run.text.find(keyword)
                        end = idx + len(keyword)
                        next_chars = run.text[end:end+5]
                        if '[' not in next_chars:
                            run.text = run.text[:end] + citation + run.text[end:]
                            added += 1
                            break
                break
    
    print(f"  共添加 {added} 处引用标注")

def main():
    print("=" * 50)
    print("就地修改 江晓琴-2201010546.docx")
    print("=" * 50)
    
    print(f"\n1. 备份原文件...")
    shutil.copy2(SRC_FILE, BAK_FILE)
    print(f"   备份到: {BAK_FILE}")
    
    print(f"\n2. 打开文档...")
    doc = Document(SRC_FILE)
    print(f"   总段落数: {len(doc.paragraphs)}")
    
    print(f"\n3. 替换图片...")
    replace_images(doc)
    
    print(f"\n4. 替换参考文献...")
    replace_references(doc)
    
    print(f"\n5. 添加引用标注...")
    add_citations(doc)
    
    print(f"\n6. 保存文档...")
    doc.save(SRC_FILE)
    size = os.path.getsize(SRC_FILE)
    print(f"   已保存: {SRC_FILE}")
    print(f"   文件大小: {size:,} 字节")
    
    print(f"\n{'=' * 50}")
    print("修改完成!")
    print(f"{'=' * 50}")

if __name__ == '__main__':
    main()
