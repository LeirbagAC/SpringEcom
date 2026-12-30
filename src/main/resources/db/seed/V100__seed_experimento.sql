INSERT INTO users (active, email, external_id, password, role, username)
VALUES (
    b'1',
    'vendedor@experimento.local',
    UNHEX('00000000000000000000000000000001'),
    '$2a$10$GZDHttKame6Br7u0VMMDP.1zYSdRpcy/TxMqc2Jls0Hwq4WL.N0IK',
    'SELLER',
    'vendedor-experimento'
);

INSERT INTO users (active, email, external_id, password, role, username)
SELECT
    b'1',
    CONCAT('user', LPAD(numbers.n, 4, '0'), '@experimento.local'),
    UNHEX(LPAD(HEX(numbers.n + 1), 32, '0')),
    '$2a$10$GZDHttKame6Br7u0VMMDP.1zYSdRpcy/TxMqc2Jls0Hwq4WL.N0IK', #Experimento123!
    'USER',
    CONCAT('user', LPAD(numbers.n, 4, '0'))
FROM (
    SELECT ones.n + tens.n * 10 + hundreds.n * 100 + 1 AS n
    FROM (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
          UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) AS ones
    CROSS JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
                UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) AS tens
    CROSS JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
                UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) AS hundreds
) AS numbers
WHERE numbers.n <= 500
ORDER BY numbers.n;

INSERT INTO product (
    active,
    brand,
    category,
    description,
    name,
    price,
    product_available,
    release_date,
    stock_quantity,
    user_id
)
SELECT
    b'1',
    'SpringEcom',
    'Experimento',
    'Produto deterministico para experimento de carga.',
    CONCAT('Produto experimento ', LPAD(numbers.n, 3, '0')),
    99.90,
    b'1',
    '2025-01-01',
    1000000,
    (SELECT id FROM users WHERE email = 'vendedor@experimento.local')
FROM (
    SELECT ones.n + tens.n * 10 + hundreds.n * 100 + 1 AS n
    FROM (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
          UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) AS ones
    CROSS JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
                UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) AS tens
    CROSS JOIN (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
                UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) AS hundreds
) AS numbers
WHERE numbers.n <= 200
ORDER BY numbers.n;
