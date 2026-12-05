create table product_stocks(
       product_id bigint primary key auto_increment,
       product_name varchar(50) unique,
       product_quantity bigint,
       product_reserved_quantity bigint
);