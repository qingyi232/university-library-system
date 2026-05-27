USE `library_management`;

-- 计算机类 - 编程/科技主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=300&h=420&fit=crop' WHERE isbn = '9787111689637';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=300&h=420&fit=crop' WHERE isbn = '9787115547914';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1627398242454-45a1465c2479?w=300&h=420&fit=crop' WHERE isbn = '9787115428028';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1509228468518-180dd4864904?w=300&h=420&fit=crop' WHERE isbn = '9787111544937';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1518770660439-4636190af475?w=300&h=420&fit=crop' WHERE isbn = '9787111544906';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1526379095098-d400fd0bf935?w=300&h=420&fit=crop' WHERE isbn = '9787115537898';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1579468118864-1b9ea3c0db4a?w=300&h=420&fit=crop' WHERE isbn = '9787115428462';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=300&h=420&fit=crop' WHERE isbn = '9787111685685';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=300&h=420&fit=crop' WHERE isbn = '9787111628285';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1677442136019-21780ecad995?w=300&h=420&fit=crop' WHERE isbn = '9787302535799';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1620712943543-bcc4688e7485?w=300&h=420&fit=crop' WHERE isbn = '9787302423287';

-- 文学类 - 阅读/文学主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=300&h=420&fit=crop' WHERE isbn = '9787020008735';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=300&h=420&fit=crop' WHERE isbn = '9787020002207';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=300&h=420&fit=crop' WHERE isbn = '9787544253994';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=300&h=420&fit=crop' WHERE isbn = '9787020002931';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=300&h=420&fit=crop' WHERE isbn = '9787020033997';

-- 科学科普类 - 宇宙/科学主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1462331940025-496dfbfc7564?w=300&h=420&fit=crop' WHERE isbn = '9787535799197';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=300&h=420&fit=crop' WHERE isbn = '9787508660752';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1485827404703-89b55fcc595e?w=300&h=420&fit=crop' WHERE isbn = '9787508660769';

-- 社科类 - 人文/社会主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac?w=300&h=420&fit=crop' WHERE isbn = '9787508647357';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1491438590914-bc09fcaaf77a?w=300&h=420&fit=crop' WHERE isbn = '9787508647364';

-- 经济管理类 - 商业/金融主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1611974789855-9c2a0a7236a3?w=300&h=420&fit=crop' WHERE isbn = '9787301189528';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=300&h=420&fit=crop' WHERE isbn = '9787300208480';

-- 数学类 - 数学/公式主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1635070041078-e363dbe005cb?w=300&h=420&fit=crop' WHERE isbn = '9787040396621';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1596495578065-6e0763fa1178?w=300&h=420&fit=crop' WHERE isbn = '9787040396638';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1509228627152-72ae9ae6848d?w=300&h=420&fit=crop' WHERE isbn = '9787040396645';

-- 英语类 - 语言/学习主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1546410531-bb4caa6b424d?w=300&h=420&fit=crop' WHERE isbn = '9787544648882';
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=300&h=420&fit=crop' WHERE isbn = '9787544648899';

-- 历史类 - 历史主题图
UPDATE book SET cover_url = 'https://images.unsplash.com/photo-1461360370896-922624d12a74?w=300&h=420&fit=crop' WHERE isbn = '9787040453706';

SELECT '封面更新完成！所有图书已使用主题相关图片' AS result;
