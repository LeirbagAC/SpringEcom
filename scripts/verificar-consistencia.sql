SELECT
    'catalogo_experimento_com_200_produtos' AS verificacao,
    IF(COUNT(*) = 200, 'PASS', 'FAIL') AS resultado,
    ABS(COUNT(*) - 200) AS falhas
FROM product;

SELECT
    'estoque_reconciliado' AS verificacao,
    IF(COUNT(*) = 0, 'PASS', 'FAIL') AS resultado,
    COUNT(*) AS falhas
FROM (
    SELECT p.id
    FROM product p
    LEFT JOIN order_item oi ON oi.product_id = p.id
    GROUP BY p.id, p.stock_quantity
    HAVING p.stock_quantity <> 1000000 - COALESCE(SUM(oi.quantity), 0)
) AS inconsistencias;

SELECT
    'estoque_nao_negativo' AS verificacao,
    IF(COUNT(*) = 0, 'PASS', 'FAIL') AS resultado,
    COUNT(*) AS falhas
FROM product
WHERE stock_quantity < 0;

SELECT
    'pedido_com_itens' AS verificacao,
    IF(COUNT(*) = 0, 'PASS', 'FAIL') AS resultado,
    COUNT(*) AS falhas
FROM (
    SELECT o.id
    FROM tb_order o
    LEFT JOIN order_item oi ON oi.order_id = o.id
    GROUP BY o.id
    HAVING COUNT(oi.id) = 0
) AS pedidos_sem_itens;
