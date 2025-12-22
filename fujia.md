# 视图

-- 1. 图书浏览视图
CREATE VIEW V_Book_Browse AS
SELECT 
    b.BookID,
    b.Title,
    CONCAT(
        b.Author1,
        IF(b.Author2 IS NOT NULL AND b.Author2 != '', CONCAT(', ', b.Author2), ''),
        IF(b.Author3 IS NOT NULL AND b.Author3 != '', CONCAT(', ', b.Author3), ''),
        IF(b.Author4 IS NOT NULL AND b.Author4 != '', CONCAT(', ', b.Author4), '')
    ) AS Authors,
    b.Publisher,
    b.Price,
    b.Keywords,
    b.CoverImage,
    b.StockQty,
    b.LocationCode,
    b.Suppliers,
    MIN(sb.SupplyPrice) AS MinSupplyPrice
FROM BOOK b
LEFT JOIN SUPPLIER_BOOK sb ON b.BookID = sb.BookID
GROUP BY 
    b.BookID,
    b.Title,
    b.Publisher,
    b.Price,
    b.Keywords,
    b.CoverImage,
    b.StockQty,
    b.LocationCode,
    b.Suppliers;

-- 2. 顾客订单列表视图
CREATE VIEW V_Customer_Order_List AS
SELECT 
    o.OrderID,
    o.CustomerID,
    c.CustomerName,
    o.OrderDate,
    o.OrderNetAmount,
    o.OrderStatus,
    o.PayStatus,
    MAX(d.DeliveryDate) AS LatestDeliveryDate,
    COUNT(oi.ItemID) AS ItemCount,
    SUM(oi.ItemQty) AS TotalQty
FROM `ORDER` o
JOIN CUSTOMER c ON o.CustomerID = c.CustomerID
LEFT JOIN ORDER_ITEM oi ON o.OrderID = oi.OrderID
LEFT JOIN DELIVERY d ON o.OrderID = d.OrderID
GROUP BY 
    o.OrderID,
    o.CustomerID,
    c.CustomerName,
    o.OrderDate,
    o.OrderNetAmount,
    o.OrderStatus,
    o.PayStatus;

-- 3. 顾客订单明细视图
CREATE VIEW V_Customer_Order_Detail AS
SELECT 
    o.OrderID,
    o.OrderDate,
    o.CustomerID,
    c.CustomerName,
    o.ShipAddress,
    o.ReceiverName,
    o.ReceiverPhone,
    oi.ItemID,
    oi.BookID,
    b.Title AS BookTitle,
    oi.ItemQty,
    oi.ItemPrice,
    oi.ItemDiscount,
    oi.ItemAmount,
    d.DeliveryDate,
    d.DeliveryQty,
    d.LogisticsInfo
FROM `ORDER` o
JOIN CUSTOMER c ON o.CustomerID = c.CustomerID
JOIN ORDER_ITEM oi ON o.OrderID = oi.OrderID
JOIN BOOK b ON oi.BookID = b.BookID
LEFT JOIN DELIVERY d ON o.OrderID = d.OrderID;

-- 4. 订单发货状态视图
CREATE VIEW V_Order_Delivery_Status AS
SELECT 
    o.OrderID,
    o.CustomerID,
    o.OrderDate,
    o.OrderNetAmount,
    o.OrderStatus,
    SUM(d.DeliveryQty) AS TotalDeliveredQty,
    COUNT(d.DeliveryID) AS DeliveryCount,
    MAX(d.DeliveryDate) AS LatestDeliveryDate,
    GROUP_CONCAT(DISTINCT d.LogisticsInfo SEPARATOR '; ') AS AllLogisticsInfo
FROM `ORDER` o
LEFT JOIN DELIVERY d ON o.OrderID = d.OrderID
GROUP BY 
    o.OrderID,
    o.CustomerID,
    o.OrderDate,
    o.OrderNetAmount,
    o.OrderStatus;

-- 5. 采购计划视图
CREATE VIEW V_Purchase_Plan AS
SELECT 
    s.ShortageID,
    s.BookID,
    b.Title AS BookTitle,
    s.CustomerID,
    s.ShortageQty,
    s.ShortageDate,
    s.ShortageSource,
    s.ShortageStatus,
    po.POID,
    po.POStatus,
    po.PODate,
    pi.POQty,
    pi.POPrice,
    sp.SupplierID,
    sp.SupplierName,
    sb.SupplyPrice,
    sb.LeadTime,
    sb.InStockFlag
FROM SHORTAGE s
JOIN BOOK b ON s.BookID = b.BookID
LEFT JOIN PURCHASE_ITEM pi ON s.ShortageID = pi.ShortageID
LEFT JOIN PURCHASE_ORDER po ON pi.POID = po.POID
LEFT JOIN SUPPLIER sp ON po.SupplierID = sp.SupplierID
LEFT JOIN SUPPLIER_BOOK sb ON sp.SupplierID = sb.SupplierID AND s.BookID = sb.BookID
ORDER BY s.ShortageDate DESC;

-- 6. 供应商供书视图
CREATE VIEW V_Supplier_Book_List AS
SELECT 
    s.SupplierID,
    s.SupplierName,
    s.ContactPerson,
    s.ContactPhone,
    sb.BookID,
    b.Title,
    b.Author1,
    b.Publisher,
    sb.SupplyPrice,
    sb.LeadTime,
    sb.InStockFlag,
    b.StockQty AS CurrentStock,
    b.Price AS RetailPrice
FROM SUPPLIER s
JOIN SUPPLIER_BOOK sb ON s.SupplierID = sb.SupplierID
JOIN BOOK b ON sb.BookID = b.BookID
ORDER BY s.SupplierName, b.Title;

-- 7. 按图书的销售统计视图
CREATE VIEW V_Sales_Statistics_ByBook AS
SELECT 
    b.BookID,
    b.Title,
    b.Author1,
    b.Publisher,
    DATE_FORMAT(o.OrderDate, '%Y-%m') AS SalesMonth,
    SUM(oi.ItemQty) AS TotalSoldQty,
    SUM(oi.ItemAmount) AS TotalSalesAmount,
    AVG(oi.ItemPrice) AS AvgSoldPrice,
    COUNT(DISTINCT o.OrderID) AS OrderCount,
    COUNT(DISTINCT o.CustomerID) AS CustomerCount
FROM ORDER_ITEM oi
JOIN `ORDER` o ON oi.OrderID = o.OrderID
JOIN BOOK b ON oi.BookID = b.BookID
WHERE o.OrderStatus IN ('已发货', '已完成')  -- 可根据实际状态调整
GROUP BY 
    b.BookID,
    b.Title,
    b.Author1,
    b.Publisher,
    DATE_FORMAT(o.OrderDate, '%Y-%m')
ORDER BY SalesMonth DESC, TotalSalesAmount DESC;



# 存储过程与触发器

-- ############### 存储过程 ###############

-- 1. sp_PayOrderFromBalance：余额支付/结算过程
DELIMITER //
CREATE PROCEDURE sp_PayOrderFromBalance(
    IN p_OrderID VARCHAR(30),
    IN p_CustomerID VARCHAR(20),
    OUT p_Result VARCHAR(100)
)
BEGIN
    DECLARE v_OrderAmount DECIMAL(14,2);
    DECLARE v_Balance DECIMAL(12,2);
    DECLARE v_CreditLevelID INT;
    DECLARE v_AllowOverdraft BOOLEAN;
    DECLARE v_OverdraftLimit DECIMAL(12,2);
    DECLARE v_UsedOverdraft DECIMAL(12,2);
    
    -- 获取订单金额
    SELECT OrderNetAmount INTO v_OrderAmount 
    FROM `ORDER` 
    WHERE OrderID = p_OrderID AND CustomerID = p_CustomerID;
    
    -- 获取顾客余额和信用等级
    SELECT c.Balance, c.CreditLevelID, cl.AllowOverdraft, cl.OverdraftLimit
    INTO v_Balance, v_CreditLevelID, v_AllowOverdraft, v_OverdraftLimit
    FROM CUSTOMER c
    JOIN CREDIT_LEVEL cl ON c.CreditLevelID = cl.CreditLevelID
    WHERE c.CustomerID = p_CustomerID;
    
    -- 计算已使用的透支额度（如果余额为负数）
    SET v_UsedOverdraft = CASE WHEN v_Balance < 0 THEN ABS(v_Balance) ELSE 0 END;
    
    -- 判断是否可以支付
    IF v_Balance >= v_OrderAmount THEN
        -- 余额足够，直接扣款
        UPDATE CUSTOMER 
        SET Balance = Balance - v_OrderAmount 
        WHERE CustomerID = p_CustomerID;
        
        UPDATE `ORDER` 
        SET PayStatus = '已支付' 
        WHERE OrderID = p_OrderID;
        
        SET p_Result = '支付成功';
        
    ELSEIF v_AllowOverdraft = TRUE AND (v_UsedOverdraft + v_OrderAmount - v_Balance) <= v_OverdraftLimit THEN
        -- 允许透支且未超过透支额度
        UPDATE CUSTOMER 
        SET Balance = Balance - v_OrderAmount 
        WHERE CustomerID = p_CustomerID;
        
        UPDATE `ORDER` 
        SET PayStatus = '已支付' 
        WHERE OrderID = p_OrderID;
        
        SET p_Result = '支付成功（使用透支额度）';
        
    ELSE
        -- 余额不足且不允许透支或超过透支额度
        SET p_Result = '支付失败：余额不足' 
            + CASE WHEN v_AllowOverdraft = FALSE THEN '，且不允许透支' 
                   WHEN (v_UsedOverdraft + v_OrderAmount - v_Balance) > v_OverdraftLimit 
                   THEN CONCAT('，已超过透支额度（限额：', v_OverdraftLimit, '）') 
                   ELSE '' END;
    END IF;
    
    -- 记录支付日志（可根据需要扩展日志表）
    INSERT INTO PAYMENT_LOG (OrderID, CustomerID, PayAmount, PayResult, PayTime)
    VALUES (p_OrderID, p_CustomerID, v_OrderAmount, p_Result, NOW());

END //
DELIMITER ;

-- 2. sp_CreatePurchaseOrderFromShortage：根据缺书生成采购单
DELIMITER //
CREATE PROCEDURE sp_CreatePurchaseOrderFromShortage(
    IN p_SupplierID VARCHAR(20),
    IN p_OperatorID VARCHAR(20),
    OUT p_POID VARCHAR(30)
)
BEGIN
    DECLARE v_POID VARCHAR(30);
    DECLARE v_ItemID INT DEFAULT 1;
    DECLARE v_BookID VARCHAR(20);
    DECLARE v_ShortageQty INT;
    DECLARE v_ShortageID VARCHAR(30);
    DECLARE v_SupplyPrice DECIMAL(10,2);
    DECLARE v_LeadTime INT;
    DECLARE done INT DEFAULT FALSE;
    
    -- 创建游标获取指定供应商的缺书记录
    DECLARE shortage_cursor CURSOR FOR
    SELECT s.ShortageID, s.BookID, s.ShortageQty, sb.SupplyPrice, sb.LeadTime
    FROM SHORTAGE s
    JOIN SUPPLIER_BOOK sb ON s.BookID = sb.BookID AND sb.SupplierID = p_SupplierID
    WHERE s.ShortageStatus = '待处理'
      AND sb.InStockFlag = TRUE
    ORDER BY s.ShortageDate;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    -- 生成采购单号（格式：PO + 年月日 + 4位随机数）
    SET v_POID = CONCAT('PO', DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(FLOOR(RAND()*10000), 4, '0'));
    SET p_POID = v_POID;
    
    -- 创建采购单
    INSERT INTO PURCHASE_ORDER (POID, SupplierID, PODate, POStatus)
    VALUES (v_POID, p_SupplierID, NOW(), '待处理');
    
    OPEN shortage_cursor;
    
    read_loop: LOOP
        FETCH shortage_cursor INTO v_ShortageID, v_BookID, v_ShortageQty, v_SupplyPrice, v_LeadTime;
        
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- 创建采购明细
        INSERT INTO PURCHASE_ITEM (POID, ItemID, BookID, POQty, POPrice, ShortageID)
        VALUES (v_POID, v_ItemID, v_BookID, v_ShortageQty, v_SupplyPrice, v_ShortageID);
        
        -- 更新缺书记录状态
        UPDATE SHORTAGE 
        SET ShortageStatus = '已生成采购单' 
        WHERE ShortageID = v_ShortageID;
        
        SET v_ItemID = v_ItemID + 1;
    END LOOP;
    
    CLOSE shortage_cursor;
    
    -- 更新采购单状态
    UPDATE PURCHASE_ORDER 
    SET POStatus = '已生成' 
    WHERE POID = v_POID;
    
    -- 记录操作日志
    INSERT INTO OPERATION_LOG (OperatorID, OperationType, TargetID, OperationTime, Details)
    VALUES (p_OperatorID, '生成采购单', v_POID, NOW(), CONCAT('根据缺书生成采购单，供应商：', p_SupplierID));

END //
DELIMITER ;

-- 3. sp_ReceivePurchase：采购到货入库过程
DELIMITER //
CREATE PROCEDURE sp_ReceivePurchase(
    IN p_POID VARCHAR(30),
    IN p_BookID VARCHAR(20),
    IN p_ActualQty INT,
    IN p_OperatorID VARCHAR(20),
    OUT p_Result VARCHAR(100)
)
BEGIN
    DECLARE v_POStatus VARCHAR(20);
    DECLARE v_PlannedQty INT;
    DECLARE v_ShortageID VARCHAR(30);
    DECLARE v_Count INT;
    
    -- 检查采购单是否存在且状态正确
    SELECT POStatus INTO v_POStatus 
    FROM PURCHASE_ORDER 
    WHERE POID = p_POID;
    
    IF v_POStatus IS NULL THEN
        SET p_Result = '采购单不存在';
        RETURN;
    END IF;
    
    IF v_POStatus NOT IN ('已生成', '待处理', '部分到货') THEN
        SET p_Result = CONCAT('采购单状态不正确（当前状态：', v_POStatus, '）');
        RETURN;
    END IF;
    
    -- 检查采购明细
    SELECT POQty, ShortageID INTO v_PlannedQty, v_ShortageID
    FROM PURCHASE_ITEM 
    WHERE POID = p_POID AND BookID = p_BookID;
    
    IF v_PlannedQty IS NULL THEN
        SET p_Result = '采购明细不存在';
        RETURN;
    END IF;
    
    -- 更新库存
    UPDATE BOOK 
    SET StockQty = StockQty + p_ActualQty 
    WHERE BookID = p_BookID;
    
    -- 更新采购明细（这里简化处理，实际可能需要记录实际到货数量）
    UPDATE PURCHASE_ITEM 
    SET POQty = p_ActualQty 
    WHERE POID = p_POID AND BookID = p_BookID;
    
    -- 更新相关缺书记录
    IF v_ShortageID IS NOT NULL THEN
        UPDATE SHORTAGE 
        SET ShortageStatus = '已到货' 
        WHERE ShortageID = v_ShortageID;
    END IF;
    
    -- 检查采购单是否全部到货
    SELECT COUNT(*) INTO v_Count 
    FROM PURCHASE_ITEM pi
    JOIN SHORTAGE s ON pi.ShortageID = s.ShortageID
    WHERE pi.POID = p_POID AND s.ShortageStatus = '已到货';
    
    SELECT COUNT(*) INTO @total_count 
    FROM PURCHASE_ITEM 
    WHERE POID = p_POID;
    
    -- 更新采购单状态
    IF v_Count = @total_count THEN
        UPDATE PURCHASE_ORDER 
        SET POStatus = '已完成' 
        WHERE POID = p_POID;
    ELSE
        UPDATE PURCHASE_ORDER 
        SET POStatus = '部分到货' 
        WHERE POID = p_POID;
    END IF;
    
    SET p_Result = '入库成功';
    
    -- 记录操作日志
    INSERT INTO OPERATION_LOG (OperatorID, OperationType, TargetID, OperationTime, Details)
    VALUES (p_OperatorID, '采购入库', p_POID, NOW(), 
            CONCAT('采购单号：', p_POID, '，图书：', p_BookID, '，数量：', p_ActualQty));

END //
DELIMITER ;

-- 4. sp_UpdateCustomerCreditLevel：批量信用等级调整过程
DELIMITER //
CREATE PROCEDURE sp_UpdateCustomerCreditLevel(
    IN p_OperatorID VARCHAR(20)
)
BEGIN
    DECLARE v_CustomerID VARCHAR(20);
    DECLARE v_TotalAmount DECIMAL(14,2);
    DECLARE v_Balance DECIMAL(12,2);
    DECLARE v_OldCreditLevelID INT;
    DECLARE v_NewCreditLevelID INT;
    DECLARE v_LevelName VARCHAR(50);
    DECLARE done INT DEFAULT FALSE;
    
    -- 创建游标遍历所有客户
    DECLARE customer_cursor CURSOR FOR
    SELECT CustomerID, TotalAmount, Balance, CreditLevelID
    FROM CUSTOMER;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN customer_cursor;
    
    read_loop: LOOP
        FETCH customer_cursor INTO v_CustomerID, v_TotalAmount, v_Balance, v_OldCreditLevelID;
        
        IF done THEN
            LEAVE read_loop;
        END IF;
        
        -- 根据消费总额和余额确定新的信用等级
        -- 这里只是示例规则，实际应根据业务需求调整
        IF v_TotalAmount >= 10000 THEN
            SET v_NewCreditLevelID = 1; -- VIP客户
        ELSEIF v_TotalAmount >= 5000 THEN
            SET v_NewCreditLevelID = 2; -- 黄金客户
        ELSEIF v_TotalAmount >= 1000 THEN
            SET v_NewCreditLevelID = 3; -- 白银客户
        ELSE
            SET v_NewCreditLevelID = 4; -- 普通客户
        END IF;
        
        -- 如果余额持续为负，降低信用等级
        IF v_Balance < -1000 THEN
            SET v_NewCreditLevelID = v_NewCreditLevelID + 1; -- 降一级
            IF v_NewCreditLevelID > 4 THEN
                SET v_NewCreditLevelID = 4;
            END IF;
        END IF;
        
        -- 如果信用等级发生变化，则更新
        IF v_NewCreditLevelID != v_OldCreditLevelID THEN
            -- 获取新的等级名称
            SELECT LevelName INTO v_LevelName 
            FROM CREDIT_LEVEL 
            WHERE CreditLevelID = v_NewCreditLevelID;
            
            -- 更新客户信用等级
            UPDATE CUSTOMER 
            SET CreditLevelID = v_NewCreditLevelID 
            WHERE CustomerID = v_CustomerID;
            
            -- 记录信用等级变更日志（需要创建CREDIT_LOG表）
            INSERT INTO CREDIT_LOG (CustomerID, OldCreditLevelID, NewCreditLevelID, ChangeReason, OperatorID, ChangeTime)
            VALUES (v_CustomerID, v_OldCreditLevelID, v_NewCreditLevelID, 
                    CONCAT('系统自动调整，消费总额：', v_TotalAmount, '，余额：', v_Balance), 
                    p_OperatorID, NOW());
        END IF;
    END LOOP;
    
    CLOSE customer_cursor;
    
    -- 记录操作日志
    INSERT INTO OPERATION_LOG (OperatorID, OperationType, TargetID, OperationTime, Details)
    VALUES (p_OperatorID, '批量信用调整', 'ALL', NOW(), '系统批量更新客户信用等级');

END //
DELIMITER ;

-- ############### 触发器 ###############

-- 1. trg_Book_Stock_NonNegative：库存非负约束触发器
DELIMITER //
CREATE TRIGGER trg_Book_Stock_NonNegative
BEFORE UPDATE ON BOOK
FOR EACH ROW
BEGIN
    IF NEW.StockQty < 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '库存量不能为负数';
    END IF;
END //
DELIMITER ;

-- 2. trg_Book_Stock_Shortage：库存不足自动生成缺书记录触发器
-- 注意：需要先在BOOK表中添加MinStockQty字段，或使用固定阈值
DELIMITER //
CREATE TRIGGER trg_Book_Stock_Shortage
AFTER UPDATE ON BOOK
FOR EACH ROW
BEGIN
    DECLARE v_MinStockQty INT DEFAULT 5; -- 设置最低库存阈值
    
    -- 当库存从高于阈值降到低于阈值时
    IF OLD.StockQty >= v_MinStockQty AND NEW.StockQty < v_MinStockQty THEN
        INSERT INTO SHORTAGE (ShortageID, BookID, ShortageQty, ShortageDate, ShortageSource, ShortageStatus)
        VALUES (
            CONCAT('ST', DATE_FORMAT(NOW(), '%Y%m%d'), LPAD(FLOOR(RAND()*10000), 4, '0')),
            NEW.BookID,
            v_MinStockQty - NEW.StockQty, -- 建议补货数量
            NOW(),
            '库存不足',
            '待处理'
        );
    END IF;
END //
DELIMITER ;

-- 3. trg_PurchaseItem_UpdateShortageStatus：采购进展驱动缺书状态更新触发器
DELIMITER //
CREATE TRIGGER trg_PurchaseItem_UpdateShortageStatus
AFTER INSERT ON PURCHASE_ITEM
FOR EACH ROW
BEGIN
    DECLARE v_POStatus VARCHAR(20);
    
    -- 当采购明细被创建时，更新相关缺书记录状态
    IF NEW.ShortageID IS NOT NULL THEN
        UPDATE SHORTAGE 
        SET ShortageStatus = '已生成采购单' 
        WHERE ShortageID = NEW.ShortageID;
    END IF;
    
    -- 获取采购单状态
    SELECT POStatus INTO v_POStatus 
    FROM PURCHASE_ORDER 
    WHERE POID = NEW.POID;
    
    -- 如果采购单已到货，更新缺书记录状态
    IF v_POStatus = '已完成' AND NEW.ShortageID IS NOT NULL THEN
        UPDATE SHORTAGE 
        SET ShortageStatus = '已到货' 
        WHERE ShortageID = NEW.ShortageID;
    END IF;
END //
DELIMITER ;

-- 4. trg_Customer_UpdateTotalAmount：客户累计消费更新触发器
DELIMITER //
CREATE TRIGGER trg_Customer_UpdateTotalAmount
AFTER UPDATE ON `ORDER`
FOR EACH ROW
BEGIN
    -- 当订单状态从"已发货"变为"已完成"时，更新客户累计消费
    IF OLD.OrderStatus = '已发货' AND NEW.OrderStatus = '已完成' THEN
        UPDATE CUSTOMER 
        SET TotalAmount = TotalAmount + NEW.OrderNetAmount 
        WHERE CustomerID = NEW.CustomerID;
    END IF;
END //
DELIMITER ;

-- 5. 辅助触发器：当采购单状态更新时，同步更新相关缺书记录
DELIMITER //
CREATE TRIGGER trg_PurchaseOrder_UpdateShortageStatus
AFTER UPDATE ON PURCHASE_ORDER
FOR EACH ROW
BEGIN
    -- 当采购单状态变为"已完成"时，更新所有相关缺书记录
    IF OLD.POStatus != '已完成' AND NEW.POStatus = '已完成' THEN
        UPDATE SHORTAGE s
        JOIN PURCHASE_ITEM pi ON s.ShortageID = pi.ShortageID
        SET s.ShortageStatus = '已到货'
        WHERE pi.POID = NEW.POID;
    END IF;
END //
DELIMITER ;