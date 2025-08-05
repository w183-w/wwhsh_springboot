-- 为user表添加status字段
ALTER TABLE user ADD COLUMN status VARCHAR(20) DEFAULT 'normal';

-- 为merchant表添加status字段
ALTER TABLE merchant ADD COLUMN status VARCHAR(20) DEFAULT 'normal';

-- 更新现有记录的status字段为normal
UPDATE user SET status = 'normal' WHERE status IS NULL;
UPDATE merchant SET status = 'normal' WHERE status IS NULL;

-- 创建反馈表
CREATE TABLE IF NOT EXISTS feedbacks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    order_no VARCHAR(255),
    user_id BIGINT,
    shop_name VARCHAR(255),
    activity_type VARCHAR(100),
    content TEXT,
    file_name VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    review_note TEXT,
    review_time DATETIME,
    submit_time DATETIME NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME
); 

-- 添加 feedback_status 字段到 user_orders 表
ALTER TABLE user_orders ADD COLUMN feedback_status VARCHAR(20) DEFAULT 'pending';

-- 更新现有订单的反馈状态
-- 如果有反馈记录，设置为 submitted
UPDATE user_orders uo 
SET feedback_status = 'submitted' 
WHERE EXISTS (
    SELECT 1 FROM feedbacks f 
    WHERE f.order_no = uo.order_no 
    AND f.status = 'approved'
);

-- 如果有被驳回的反馈记录，设置为 rejected
UPDATE user_orders uo 
SET feedback_status = 'rejected' 
WHERE EXISTS (
    SELECT 1 FROM feedbacks f 
    WHERE f.order_no = uo.order_no 
    AND f.status = 'rejected'
);

-- 如果有待审核的反馈记录，设置为 submitted
UPDATE user_orders uo 
SET feedback_status = 'submitted' 
WHERE EXISTS (
    SELECT 1 FROM feedbacks f 
    WHERE f.order_no = uo.order_no 
    AND f.status = 'pending'
); 