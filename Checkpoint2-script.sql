-- ============================================================================
-- CSE 111 Fall 2026: Project Checkpoint 2 Script
-- Project Title: Electric Vehicle Parts Store
-- Team Members: Nick Lotter, Nathan Caridad
-- File: Checkpoint2-script.sql
-- ============================================================================

-- ============================================================================
-- SCHEMA MODIFICATIONS SINCE CHECKPOINT 1
-- ============================================================================
-- Modifications:
-- 1. Explicitly defined composite primary keys and foreign key references 
--    (part_id and supplier_id) inside the [Part Supplier] junction table to 
--    fully support many-to-many relationship mapping and SQLite cascading constraints.
-- 2. Added foreign key references linking the [Part] table to [Brand] and 
--    [Manufacturer] entities to streamline brand-to-part association queries.
-- 3. Created performance indexes on frequently filtered columns, such as 
--    Part(category) and Vehicle Model(powertrain_type), to optimize execution 
--    speeds for intermediate aggregation and join statements.
-- ============================================================================

-- ============================================================================
-- MEMBER CONTRIBUTIONS SUMMARY (GROUPED AT THE TOP)
-- ============================================================================
-- Identify the member contributions to each query or modification statement
-- below. Each statement must sum to 100% across the 2 team members.
--
-- SECTION 1: SIMPLE STATEMENTS
-- Statement 01: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 02: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 03: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 04: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 05: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 06: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 07: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 08: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 09: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 10: Nick Lotter: 0%, Nathan Caridad: 100%
--
-- SECTION 2: INTERMEDIATE STATEMENTS
-- Statement 11: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 12: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 13: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 14: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 15: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 16: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 17: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 18: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 19: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 20: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 21: Nick Lotter: 100%, Nathan Caridad: 0%
--
-- SECTION 3: COMPLEX STATEMENTS
-- Statement 22: Nick Lotter: 0%, Nathan Caridad: 100%
-- Statement 23: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 24: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 25: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 26: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 27: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 28: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 29: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 30: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 31: Nick Lotter: 100%, Nathan Caridad: 0%
-- Statement 32: Nick Lotter: 100%, Nathan Caridad: 0%
-- ============================================================================

-- Ensure SQLite foreign key constraints are enforced
PRAGMA foreign_keys = ON;

-- Set output format for readability during evaluation
.headers on
.mode column

-- ============================================================================
-- SECTION 1: SIMPLE STATEMENTS (Roughly 10 Statements)
-- Focus: Single-table projections/filters, simple inserts/updates/deletes, 
--        basic sorting, simple aggregate functions, and pattern matching.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Statement 01: Expensive Price Part Filter
-- Explanation: Finds all parts with a unit price more than $1000
-- ----------------------------------------------------------------------------
SELECT part_name, unit_price
FROM part 
WHERE unit_price > 1000


-- ----------------------------------------------------------------------------
-- Statement 02: Distinct Part Categories
-- Explanation: List all unique part categories
-- ----------------------------------------------------------------------------
SELECT DISTINCT category
FROM part

-- Statement 03: Find motor parts
-- Explanation: Find the part id, name, category, and stock quantity of all parts whose category contains 'motor'
-- ----------------------------------------------------------------------------
SELECT part_id, part_name, category, stock_qty
FROM part
WHERE category LIKE '%Motor%'

-- ----------------------------------------------------------------------------
-- Statement 04: Out of Stock search 
-- Explanation: Find part id, name, and categort of parts that are out of stock in store.
-- ----------------------------------------------------------------------------
SELECT part_id, part_name, category
FROM part
WHERE stock_qty = 0

-- ----------------------------------------------------------------------------
-- Statement 05: Insert New Supplier
-- Explanation: Record a new supplier
-- ----------------------------------------------------------------------------
INSERT INTO Supplier (supplier_id, supplier_name, contact_info)
VALUES (6, 'Auto Supplies', 'contact@auto.com')

-- ----------------------------------------------------------------------------
-- Statement 06: Modify Supplier Contact Information
-- Explanation: Update an existing supplier's email
-- ----------------------------------------------------------------------------
UPDATE Supplier
SET contact_info = 'sales@newautoparts.com'
WHERE supplier_id = 3
-- ----------------------------------------------------------------------------
-- Statement 07: Insert new vehicle model
-- Explanation: Record a new vehicle model
-- ----------------------------------------------------------------------------
INSERT INTO Vehicle_Model (model_id, model_name, make, year, powertrain_type)
VALUES (11, 'Equinox EV', 'Chevrolet', 2025, 'BEV')

-- ----------------------------------------------------------------------------
-- Statement 08: Remove Vehicle Model
-- Explanation: Remove a specific vehicle model by its model id.
-- ----------------------------------------------------------------------------
DELETE FROM Vehicle_Model
WHERE model_id = 11;

-- ----------------------------------------------------------------------------
-- Statement 09: Least and Most priced parts
-- Explanation: Find the parts that have the lowest price and highest price respectively.
-- ----------------------------------------------------------------------------
SELECT MIN(unit_price) AS cheapest_part, MAX(unit_price) AS most_expensive_part
FROM Part

-- ----------------------------------------------------------------------------
-- Statement 10: Reduce part's price
-- Explanation: Update a part's price by giving it a 15% reduction.
-- ----------------------------------------------------------------------------
UPDATE Part
SET unit_price = unit_price * 0.85
WHERE part_id = 1;


-- ============================================================================
-- SECTION 2: INTERMEDIATE STATEMENTS (Roughly 10 Statements)
-- Focus: Multi-table inner joins, left outer joins, aggregation with GROUP BY 
--        and HAVING, scalar subqueries, table aliasing, and conditional updates.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Statement 11: Parts Supplied Below Retail Price
-- Explanation: Identify parts that have a supplier price lower than the store price,
--              and the difference in price.
-- ----------------------------------------------------------------------------
SELECT p.part_name, s.supplier_name, p.unit_price AS retail_price, ps.supply_price, (
p.unit_price - ps.supply_price) AS price_difference
FROM part p
INNER JOIN Part_Supplier ps ON p.part_id = ps.part_id
INNER JOIN Supplier s ON ps.supplier_id = s.supplier_id
WHERE ps.supply_price < p.unit_price
-- ----------------------------------------------------------------------------
-- Statement 12: Suppliers and their supplied parts
-- Explanation: Find all suppliers and the parts they currently supply,
--              including suppliers who don't currently supply parts.
-- ----------------------------------------------------------------------------
SELECT s.supplier_id, s.supplier_name, p.part_name, ps.supply_price, ps.lead_time_days
FROM supplier s
LEFT OUTER JOIN part_supplier ps ON s.supplier_id = s.supplier_id
LEFT OUTER JOIN part p ON ps.part_id = p.part_id
-- ----------------------------------------------------------------------------
-- Statement 13: Suppliers with multiple parts
-- Explanation: Find suppliers who provide two or more parts, and the number of parts they supply.
-- ----------------------------------------------------------------------------
SELECT s.supplier_name, COUNT(ps.part_id) AS total_parts
FROM supplier s
JOIN part_supplier ps ON s.supplier_id = ps.supplier_id
GROUP s.supplier_name
HAVING COUNT(ps.part_id) >= 2
-- ----------------------------------------------------------------------------
-- Statement 14: High value Inventory Categories
-- Explanation: Find average price and number of parts of part categories with average part price greater than $800.
-- ----------------------------------------------------------------------------
SELECT category, AVG(unit_price) AS average_price, COUNT(part_id) AS total_parts
FROM Part
GROUP BY category
HAVING AVG(unit_price) > 500
-- ----------------------------------------------------------------------------
-- Statement 15: Restock Low-Stock Parts
-- Explanation: Automatically restock parts whose quantity is below reorder threshold by increasing quantity by 20.
-- ----------------------------------------------------------------------------
UPDATE PART 
SET stock_qty = stock_qty + 20
WHERE stock_qty <= reorder_threshold
-- ----------------------------------------------------------------------------
-- Statement 16: Parts Above Average for Category
-- Explanation: Find all part and their price where the price is higher than the average price for their respective category.
-- ----------------------------------------------------------------------------
SELECT p.part_id, p.part_name, p.category, p.unit_price
FROM part p
WHERE p.unit_price > (
    SELECT AVG(p2.unit_price)
    FROM part p2
    WHERE p2.category = p.category)
-- ----------------------------------------------------------------------------
-- Statement 17: Total supplier inventory cost
-- Explanation: Compute the total cost of the inventory for each supplier
-- ----------------------------------------------------------------------------
SELECT
    s.supplier_name, p.part_name, p.stock_qty, ps.supply_price,
    (p.stock_qty * ps.supply_price) AS total_cost
FROM Supplier s
JOIN Part_Supplier ps ON s.supplier_id = ps.supplier_id
JOIN Part p ON ps.part_id = p.part_id
ORDER BY total_supply_cost DESC;
-- ----------------------------------------------------------------------------
-- Statement 18: Brand and Manufacturer Link
-- Explanation: The brand and manufacturer brands are linked to show which 
-- brand is owned by specific manufacturers.
-- ----------------------------------------------------------------------------
SELECT b.brand_name, m.manufacturer_name
FROM brand b 
JOIN manufacturer m ON b.manufacturer_id = m.manufacturer_id;
-- ----------------------------------------------------------------------------
-- Statement 19: Parts By Vehicle Powertrain
-- Explanation: The parts, vehicle models, and uses relations are joined to list
-- components compatible with Battery Electric Vehicles (BEV).
-- ----------------------------------------------------------------------------
SELECT p.part_name, vm.model_name, vm.powertrain_type
FROM part p 
JOIN uses u ON p.part_id = u.part_id
JOIN vehicle model vm ON p.model_id = vm.model_id
WHERE vm.powertrain_type = 'BEV';
-- ----------------------------------------------------------------------------
-- Statement 20: Maximum Supply Price per Supplier
-- Explanation: The supplier names and supply records are grouped to find the
-- maximum supply price offered by each vendor.
-- ----------------------------------------------------------------------------
SELECT s.supplier_name, MAX(ps.supply_price) AS max_supply_price
FROM supplier s 
JOIN part supplier ps ON s.supplier_id = ps.supplier_id
GROUP BY s.supplier_name;
-- ----------------------------------------------------------------------------
-- Statement 21: Part, Manufacturer, and Country Join
-- Explanation: The part, manufacturer, and country names are extracted from
-- their tables to form a new table without repetition.          
-- ----------------------------------------------------------------------------
SELECT DISTINCT p.part_name, m.manfacturer_name, c.country_name
FROM part p 
JOIN manufacturer m ON p.manufacturer_id = m.manufacturer_id
JOIN country c ON m.country_id = c.country_id;
-- ----------------------------------------------------------------------------

-- ============================================================================
-- SECTION 3: COMPLEX STATEMENTS (Roughly 10 Statements)
-- Focus: Correlated subqueries (EXISTS/NOT EXISTS), set operations 
--        (UNION, INTERSECT, EXCEPT), Common Table Expressions (WITH / CTEs), 
--        window functions (ROW_NUMBER, DENSE_RANK), VIEW creation/querying, 
--        multi-condition triggers, and complex analytics.
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Statement 22: Intersection of High value parts with multiple supplier
-- Explanation: Find products that are priced above $1000 and are supplied by at least two suppliers.
-- ----------------------------------------------------------------------------
SELECT part_id, part_name, category
FROM Part
WHERE unit_price > 1000

INTERSECT

SELECT p.part_id, p.part_name, p.category
FROM Part p
JOIN Part_Supplier ps ON p.part_id = ps.part_id
GROUP BY p.part_id, p.part_name, p.category
HAVING COUNT(DISTINCT ps.supplier_id) >= 2;
-- ----------------------------------------------------------------------------
-- Statement 23: Suppliers with High-Value Parts (Correlated Subquery)
-- Explanation: Uses a correlated subquery with EXISTS to find all suppliers who 
-- provide at least one part priced above $500.
-- ----------------------------------------------------------------------------
SELECT s.supplier_name, s.contact_info
FROM supplier s
WHERE EXISTS (
    SELECT 1 
    FROM part supplier ps 
    JOIN part p ON ps.part_id = p.part_id 
    WHERE ps.supplier_id = s.supplier_id AND p.unit_price > 500
);
-- ----------------------------------------------------------------------------
-- Statement 24: Unassigned Vehicle Models (Set Difference)
-- Explanation: Uses the EXCEPT set operation to find vehicle model IDs that 
-- do not currently have any linked parts in the store inventory.
-- ----------------------------------------------------------------------------
SELECT vm.model_id, vm.model_name
FROM vehicle model vm

EXCEPT

SELECT vm.model_id, vm.model_name
FROM vehicle model vm
JOIN Uses u ON vm.model_id = u.model_id;
-- ----------------------------------------------------------------------------
-- Statement 25: Total Inventory Value per Category (Common Table Expression)
-- Explanation: Uses a Common Table Expression (CTE) to calculate the total stock 
-- value grouped by category.
-- ----------------------------------------------------------------------------
WITH CategoryInventory AS (
    SELECT category, SUM(stock_qty * unit_price) AS total_value
    FROM Part
    GROUP BY category
)
SELECT category, total_value
FROM CategoryInventory
ORDER BY total_value DESC;
-- ----------------------------------------------------------------------------
-- Statement 26: Ranking Parts by Price within Category (Window Function)
-- Explanation: Uses the ROW_NUMBER() window function to assign a sequential rank 
-- to parts ordered by unit price within each individual category.
-- ----------------------------------------------------------------------------
SELECT 
    category,
    part_name,
    unit_price,
    ROW_NUMBER() OVER (PARTITION BY category ORDER BY unit_price DESC) AS price_rank
FROM Part;
-- ----------------------------------------------------------------------------
-- Statement 27: Dense Ranking of Parts Storewide (Window Function)
-- Explanation: Uses the DENSE_RANK() window function to rank all parts storewide 
-- based on their unit price without gaps in ranking values.
-- ----------------------------------------------------------------------------
SELECT 
    part_name,
    category,
    unit_price,
    DENSE_RANK() OVER (ORDER BY unit_price DESC) AS store_price_rank
FROM Part;
-- ----------------------------------------------------------------------------
-- Statement 28: Low Stock Alert View Creation (View Definition)
-- Explanation: Creates a reusable database view named LowStockAlerts that dynamically 
-- filters parts whose stock quantity has fallen below their reorder threshold.
-- ----------------------------------------------------------------------------
CREATE VIEW LowStockAlerts AS
SELECT part_id, part_name, stock_qty, reorder_threshold
FROM Part
WHERE stock_qty <= reorder_threshold;
-- ----------------------------------------------------------------------------
-- Statement 29: Retrieve Low Stock Alerts from View (Querying View)
-- Explanation: Queries the newly created LowStockAlerts view to list all items 
-- currently requiring store manager reordering attention.
-- ----------------------------------------------------------------------------
SELECT part_id, part_name, stock_qty, reorder_threshold
FROM LowStockAlerts;
-- ----------------------------------------------------------------------------
-- Statement 30: Stock Status Classification Using CASE (Conditional Expression)
-- Explanation: Uses a CASE expression to evaluate stock levels and label each part's 
-- inventory health as 'Out of Stock', 'Critical', 'Low', or 'Sufficient'.
-- ----------------------------------------------------------------------------
SELECT 
    part_name,
    stock_qty,
    reorder_threshold,
    CASE 
        WHEN stock_qty = 0 THEN 'Out of Stock'
        WHEN stock_qty <= reorder_threshold THEN 'Critical'
        WHEN stock_qty <= (reorder_threshold * 2) THEN 'Low'
        ELSE 'Sufficient'
    END AS stock_status
FROM Part;
-- ----------------------------------------------------------------------------
-- Statement 31: Restock Alert Log Trigger (Database Trigger)
-- Explanation: Creates a trigger that automatically logs entries into a history table 
-- whenever a part's stock quantity is updated to or below its reorder threshold.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS RestockLog (
    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
    part_id INTEGER,
    old_qty INTEGER,
    new_qty INTEGER,
    log_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER trg_low_stock_alert
AFTER UPDATE OF stock_qty ON Part
WHEN NEW.stock_qty <= NEW.reorder_threshold
BEGIN
    INSERT INTO RestockLog (part_id, old_qty, new_qty)
    VALUES (NEW.part_id, OLD.stock_qty, NEW.stock_qty);
END;
-- ----------------------------------------------------------------------------
-- Statement 32: Union of Domestic and Foreign Suppliers (Set Operation)
-- Explanation: Uses the UNION set operation to combine lists of suppliers operating 
-- in domestic regions versus those in international regions.
-- ----------------------------------------------------------------------------
SELECT s.supplier_name, c.country_name, c.regions_type
FROM Supplier s
JOIN Country c ON s.country_id = c.country_id
WHERE c.regions_type = 'Domestic'

UNION

SELECT s.supplier_name, c.country_name, c.regions_type
FROM Supplier s
JOIN Country c ON s.country_id = c.country_id
WHERE c.regions_type = 'Foreign';