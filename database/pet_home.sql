CREATE DATABASE IF NOT EXISTS pet_home DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pet_home;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pet_order;
DROP TABLE IF EXISTS pet_adoption;
DROP TABLE IF EXISTS pet_fostering;
DROP TABLE IF EXISTS stray_report;
DROP TABLE IF EXISTS pet_product;
DROP TABLE IF EXISTS pet_room;
DROP TABLE IF EXISTS pet;
DROP TABLE IF EXISTS sys_announcement;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_admin;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE sys_admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员信息表';

CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  phone VARCHAR(20),
  avatar VARCHAR(255),
  balance DECIMAL(10,2) NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

CREATE TABLE pet (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  category VARCHAR(20) NOT NULL COMMENT 'DOG/CAT/OTHER',
  breed VARCHAR(50),
  age VARCHAR(30),
  gender VARCHAR(10),
  image VARCHAR(255),
  health_status VARCHAR(100),
  personality VARCHAR(255),
  description TEXT,
  status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE/ADOPTING/ADOPTED',
  source VARCHAR(30) NOT NULL DEFAULT 'PLATFORM' COMMENT 'PLATFORM/RESCUED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_pet_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物信息表';

CREATE TABLE pet_room (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_no VARCHAR(30) NOT NULL UNIQUE,
  room_type VARCHAR(30) NOT NULL DEFAULT '标准间',
  price_per_day DECIMAL(10,2) NOT NULL DEFAULT 0,
  image VARCHAR(255),
  description VARCHAR(255),
  status VARCHAR(30) NOT NULL DEFAULT 'FREE' COMMENT 'FREE/OCCUPIED/MAINTENANCE',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物房间表';

CREATE TABLE pet_adoption (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  pet_id BIGINT NOT NULL,
  reason VARCHAR(500),
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/RETURNED',
  audit_remark VARCHAR(500),
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  audit_time DATETIME,
  INDEX idx_adoption_user(user_id),
  INDEX idx_adoption_pet(pet_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物领养表';

CREATE TABLE pet_fostering (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  pet_name VARCHAR(50) NOT NULL,
  pet_type VARCHAR(30) NOT NULL,
  room_id BIGINT,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  notes VARCHAR(500),
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/BOARDING/COMPLETED/CANCELLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_fostering_user(user_id),
  INDEX idx_fostering_room(room_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物寄养表';

CREATE TABLE pet_product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  category VARCHAR(40) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  image VARCHAR(255),
  description VARCHAR(500),
  status VARCHAR(20) NOT NULL DEFAULT 'ON_SALE' COMMENT 'ON_SALE/OFF_SALE',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物用品表';

CREATE TABLE pet_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(50) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(80) NOT NULL,
  product_image VARCHAR(255),
  quantity INT NOT NULL DEFAULT 1,
  total_amount DECIMAL(10,2) NOT NULL,
  receiver_name VARCHAR(50) NOT NULL,
  receiver_phone VARCHAR(20) NOT NULL,
  receiver_address VARCHAR(255) NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING_SHIPMENT' COMMENT 'PENDING_SHIPMENT/SHIPPED/RECEIVED/CANCELLED',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  ship_time DATETIME,
  receive_time DATETIME,
  INDEX idx_order_user(user_id),
  INDEX idx_order_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买订单表';

CREATE TABLE stray_report (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  location VARCHAR(150) NOT NULL,
  description VARCHAR(500),
  image VARCHAR(255),
  contact VARCHAR(50),
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PROCESSED',
  result_remark VARCHAR(500),
  rescued_pet_id BIGINT,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  process_time DATETIME,
  INDEX idx_stray_user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流浪宠物上报表';

CREATE TABLE sys_announcement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(120) NOT NULL,
  content TEXT NOT NULL,
  publisher VARCHAR(50) NOT NULL DEFAULT '宠物之家',
  status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED' COMMENT 'PUBLISHED/DRAFT',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- 默认密码均为 123456（BCrypt）
INSERT INTO sys_admin(username,password,nickname,role) VALUES
('admin','$2b$12$fOhTl9qDNeETp/NTdLtR3.9VNoXPIi4gGYDVB.JHc6RHkiph.i2y.','超级管理员','SUPER_ADMIN'),
('manager','$2b$12$fOhTl9qDNeETp/NTdLtR3.9VNoXPIi4gGYDVB.JHc6RHkiph.i2y.','运营管理员','ADMIN');

INSERT INTO sys_user(username,password,nickname,phone,balance) VALUES
('zhangsan','$2b$12$fOhTl9qDNeETp/NTdLtR3.9VNoXPIi4gGYDVB.JHc6RHkiph.i2y.','橘子汽水','13800000001',268.00),
('lisi','$2b$12$fOhTl9qDNeETp/NTdLtR3.9VNoXPIi4gGYDVB.JHc6RHkiph.i2y.','晚风与猫','13800000002',520.00),
('wangwu','$2b$12$fOhTl9qDNeETp/NTdLtR3.9VNoXPIi4gGYDVB.JHc6RHkiph.i2y.','小满','13800000003',86.50);

INSERT INTO pet(name,category,breed,age,gender,image,health_status,personality,description,status,source) VALUES
('奶糖','DOG','柯基','1岁','妹妹','/assets/pets/dog-1.jpg','已驱虫 / 已绝育','亲人、贪吃、喜欢散步','圆滚滚的小短腿，见到人就摇尾巴，适合有陪伴时间的家庭。','AVAILABLE','PLATFORM'),
('豆包','DOG','中华田园犬','8个月','弟弟','/assets/pets/dog-2.jpg','已驱虫 / 待绝育','活泼、聪明、适应力强','被救助后恢复良好，学习指令很快，适合新手家庭。','AVAILABLE','RESCUED'),
('云朵','CAT','英短蓝白','2岁','妹妹','/assets/pets/cat-1.jpg','已免疫 / 已绝育','安静、粘人、爱晒太阳','性格温顺，会使用猫砂盆，喜欢在窗边看风景。','AVAILABLE','PLATFORM'),
('芝麻','CAT','狸花猫','1岁半','弟弟','/assets/pets/cat-2.jpg','已驱虫 / 已免疫','好奇、机灵、爱玩逗猫棒','精力充沛但很亲人，适合愿意陪玩的家庭。','AVAILABLE','RESCUED'),
('雪球','CAT','布偶混血','3岁','妹妹','/assets/pets/cat-3.jpg','已免疫 / 已绝育','温柔、慢热、喜欢安静','适应期稍长，熟悉后会主动靠近，适合安静稳定的环境。','AVAILABLE','PLATFORM'),
('可乐','DOG','边牧混血','2岁','弟弟','/assets/pets/dog-3.jpg','已驱虫 / 已绝育','聪明、活跃、喜欢互动','需要一定运动量，适合有时间散步和互动的家庭。','AVAILABLE','RESCUED');

INSERT INTO pet_room(room_no,room_type,price_per_day,image,description,status) VALUES
('A101','阳光单间',68.00,'/assets/products/room-1.svg','落地窗、独立活动区、每日清洁','FREE'),
('A102','阳光单间',68.00,'/assets/products/room-1.svg','落地窗、独立活动区、每日清洁','OCCUPIED'),
('B201','猫咪主题房',58.00,'/assets/products/room-2.svg','猫爬架、安静区域、独立猫砂区','FREE'),
('B202','猫咪主题房',58.00,'/assets/products/room-2.svg','猫爬架、安静区域、独立猫砂区','MAINTENANCE'),
('C301','家庭套房',128.00,'/assets/products/room-3.svg','大空间、双人陪护位、监控查看','FREE');

INSERT INTO pet_product(name,category,price,stock,image,description,status) VALUES
('鲜肉全价犬粮 2kg','狗狗主食',89.00,48,'/assets/products/food-dog.svg','高蛋白配方，适合成犬日常食用。','ON_SALE'),
('低敏猫粮 1.8kg','猫咪主食',109.00,36,'/assets/products/food-cat.svg','温和配方，添加鱼油与益生元。','ON_SALE'),
('宠物除虱喷雾','清洁护理',45.00,72,'/assets/products/spray.svg','植物配方，外出回家后日常护理。','ON_SALE'),
('耐用磨牙玩具','玩具互动',29.90,120,'/assets/products/toy.svg','天然橡胶材质，适合中小型犬。','ON_SALE'),
('猫咪逗猫棒套装','玩具互动',19.90,98,'/assets/products/cat-toy.svg','可替换羽毛头，满足猫咪追逐天性。','ON_SALE'),
('出行航空箱','出行用品',159.00,22,'/assets/products/carrier.svg','加厚材质，透气安全，适合短途出行。','ON_SALE');

INSERT INTO sys_announcement(title,content,publisher,status) VALUES
('周末领养开放日','本周六 10:00—17:00 举办领养开放日，欢迎提前预约到访。','宠物之家','PUBLISHED'),
('秋季驱虫提醒','换季期间请按时为宠物进行体内外驱虫，如有异常及时联系医生。','宠物之家','PUBLISHED'),
('寄养房间预约说明','节假日房间紧张，建议提前 3 天提交寄养申请。','宠物之家','PUBLISHED');

INSERT INTO pet_adoption(user_id,pet_id,reason,status,audit_remark,audit_time) VALUES
(1,2,'家里有院子，希望给它一个稳定的家。','APPROVED','资料完整，回访通过。',NOW());

UPDATE pet SET status='ADOPTED' WHERE id=2;

INSERT INTO pet_fostering(user_id,pet_name,pet_type,room_id,start_date,end_date,notes,status) VALUES
(2,'团子','CAT',2,DATE_ADD(CURDATE(), INTERVAL -1 DAY),DATE_ADD(CURDATE(), INTERVAL 2 DAY),'自带猫粮和常用玩具','BOARDING');

INSERT INTO pet_order(order_no,user_id,product_id,product_name,product_image,quantity,total_amount,receiver_name,receiver_phone,receiver_address,status,ship_time) VALUES
('PH202612160001',3,1,'鲜肉全价犬粮 2kg','/assets/products/food-dog.svg',1,89.00,'小满','13800000003','山东省济南市历下区泉城路 18 号','SHIPPED',NOW());

INSERT INTO stray_report(user_id,title,location,description,image,contact,status) VALUES
(3,'小区门口发现一只小猫','和平路 21 号小区东门','看起来没有主人，精神尚可，暂时在花坛边。','/assets/pets/cat-2.jpg','13800000003','PENDING');


