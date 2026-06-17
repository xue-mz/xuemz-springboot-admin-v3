insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('1','workbench','Layout','0','/home','0','0','0','首页','home','0','0','0','0','router.workbench','2024-04-15 14:58:30','2024-04-15 14:58:30');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('2','home','views/home/home','1','/home/index','0','0','0','首页','home','1','0','0','0','router.home','2024-04-15 14:58:30','2024-04-15 14:58:30');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('11','manage','Layout','0','/manage','0','0','1','系统管理','menu','0','0','0','0','router.manage','2024-04-15 14:58:31','2024-04-15 14:58:31');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('12','manage_menu','views/manage/menu/menu','11','/manage/menu','0','0','0','菜单管理','menuSetting','0','0','0','0','router.manage_menu','2024-04-15 14:58:31','2024-04-15 14:58:31');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('13','roles','views/manage/roles/roles','11','/manage/roles','0','0','0','角色管理','roles','0','0','0','0','router.manage_roles','2024-04-15 14:58:31','2024-04-15 14:58:31');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('14','user','views/manage/user/user','11','/manage/user','0','0','0','用户管理','manageUser','0','0','0','0','router.manage_user','2024-04-15 14:58:31','2024-04-15 14:58:31');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('20','dev_tools','Layout','0','/devtools','1','0','1','开发者工具','chajian','0','0','0','0','router.dev_tools','2024-04-15 14:58:31','2024-04-15 14:58:31');
insert into `sys_menu` (`menu_id`, `name`, `component`, `parent_id`, `path`, `order_num`, `hidden`, `always_show`, `title`, `icon`, `affix`, `no_tags_view`, `keep_alive`, `is_link`, `i18n_key`, `creation_time`, `update_time`) values('15','codegen','views/tools/codegen/codegen','20','/devtools/codegen','0','0','0','代码生成','chajian','0','0','0','0','router.codegen','2024-04-15 14:58:31','2024-04-15 14:58:31');

insert into `sys_role` (`role_code`, `role_name`, `role_status`) values('admin','管理员','1');
insert into `sys_role` (`role_code`, `role_name`, `role_status`) values('superAdmin','超级管理员','1');

insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','1','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','2','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','11','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','12','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','13','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','14','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','20','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('superAdmin','15','2026-05-02 13:34:44','2026-05-02 13:34:44');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('admin','1','2026-05-20 21:36:22','2026-05-20 21:36:22');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('admin','2','2026-05-20 21:36:22','2026-05-20 21:36:22');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('admin','14','2026-05-20 21:36:22','2026-05-20 21:36:22');
insert into `sys_role_menu` (`role_code`, `menu_id`, `creation_time`, `update_time`) values('admin','11','2026-05-20 21:36:22','2026-05-20 21:36:22');

insert into `sys_user` (`id`, `account`, `user_name`, `password`, `state`, `is_multi_login`, `creation_time`, `update_time`) values('1','admin','管理员账号','$2a$10$uMm6K.23.LxJDtk3LJbBIeHeZQEyCFlSOeJYwzfHbSjlU97bzQcKe','1','1','2024-04-08 09:33:47','2026-06-11 17:28:27');

insert into `sys_user_role` (`account`, `role_code`) values('admin','superAdmin');
