create table order_details(
      order_details_id bigint primary key auto_increment,
      order_code varchar(50) unique,
      client_id bigint,
      client_address_id BIGINT,
      order_timestamp timestamp,
      total_amount DECIMAL(19, 4),
      status varchar(35)
);


create table order_items(
    order_items_id bigint primary key auto_increment,
    order_code varchar(50),
    product_id bigint,
    quantity bigint,
    product_price Decimal(19, 4),
    product_name varchar(50)
);

create table product_details(
    product_details_id bigint primary key auto_increment,
    product_name varchar(50) unique,
    product_price decimal(19, 4)
);