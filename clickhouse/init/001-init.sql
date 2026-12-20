CREATE DATABASE IF NOT EXISTS dashboard_analytics;
CREATE USER IF NOT EXISTS analytics_readonly IDENTIFIED WITH plaintext_password BY 'dashboard';
GRANT SELECT ON dashboard_analytics.* TO analytics_readonly;
USE dashboard_analytics;

CREATE TABLE IF NOT EXISTS customers (
 customer_id UInt32, customer_name String, email String, city String, country String,
 created_at Date, company_id UInt32
) ENGINE = MergeTree ORDER BY (company_id, customer_id);

CREATE TABLE IF NOT EXISTS products (
 product_id UInt32, product_name String, category String, price Decimal(10,2), company_id UInt32
) ENGINE = MergeTree ORDER BY (company_id, product_id);

CREATE TABLE IF NOT EXISTS orders (
 order_id UInt32, customer_id UInt32, order_date Date, total_amount Decimal(12,2),
 order_status String, company_id UInt32
) ENGINE = MergeTree ORDER BY (company_id, order_date, order_id);

CREATE TABLE IF NOT EXISTS order_items (
 item_id UInt32, order_id UInt32, product_id UInt32, quantity UInt16,
 unit_price Decimal(10,2), company_id UInt32
) ENGINE = MergeTree ORDER BY (company_id, order_id, item_id);

CREATE TABLE IF NOT EXISTS employees (
 employee_id UInt32, employee_name String, department String, salary Decimal(12,2),
 joining_date Date, company_id UInt32
) ENGINE = MergeTree ORDER BY (company_id, employee_id);

CREATE TABLE IF NOT EXISTS support_tickets (
 ticket_id UInt32, customer_id UInt32, department String, status String,
 priority String, created_at Date, resolved_at Nullable(Date), company_id UInt32
) ENGINE = MergeTree ORDER BY (company_id, created_at, ticket_id);

INSERT INTO customers
SELECT number + 1,
 concat('Customer ', toString(number + 1)),
 concat('customer', toString(number + 1), '@example.com'),
 arrayElement(['New York','London','Mumbai','Berlin','Sydney','Toronto','Singapore','Dubai'], (number % 8)+1),
 arrayElement(['United States','United Kingdom','India','Germany','Australia','Canada','Singapore','UAE'], (number % 8)+1),
 toDate('2023-01-01') + (number % 730),
 (number % 2)+1
FROM numbers(1200);

INSERT INTO products
SELECT number + 1,
 arrayElement(['Analytics Pro','Cloud Storage','Support Plus','CRM Suite','Data Hub','Security Pack','Email Marketing','API Gateway'], (number % 8)+1),
 arrayElement(['Software','Infrastructure','Services','Security','Marketing'], (number % 5)+1),
 toDecimal64(30 + (number % 470) + (number % 10)*0.99,2),
 (number % 2)+1
FROM numbers(240);

INSERT INTO orders
SELECT number + 1, (number % 1200)+1,
 toDate('2024-01-01') + (number % 730),
 toDecimal64(80 + (number % 4950) + (number % 100)*0.25,2),
 arrayElement(['completed','pending','cancelled','processing'], (number % 4)+1),
 (number % 2)+1
FROM numbers(2200);

INSERT INTO order_items
SELECT number + 1, (number % 2200)+1, (number % 240)+1,
 1 + (number % 5),
 toDecimal64(30 + (number % 470),2),
 (number % 2)+1
FROM numbers(6600);

INSERT INTO employees
SELECT number + 1,
 concat('Employee ', toString(number + 1)),
 arrayElement(['Sales','Engineering','Support','Marketing','Finance','Operations'], (number % 6)+1),
 toDecimal64(45000 + (number % 95000),2),
 toDate('2018-01-01') + (number % 2600),
 (number % 2)+1
FROM numbers(600);

INSERT INTO support_tickets
SELECT number + 1, (number % 1200)+1,
 arrayElement(['Technical','Billing','Sales','Account','General'], (number % 5)+1),
 arrayElement(['open','in_progress','resolved','closed'], (number % 4)+1),
 arrayElement(['low','medium','high','critical'], (number % 4)+1),
 toDate('2024-01-01') + (number % 730),
 if(number % 3 = 0, toNullable(toDate('2024-01-01') + (number % 730) + 3), CAST(NULL AS Nullable(Date))),
 (number % 2)+1
FROM numbers(1800);
