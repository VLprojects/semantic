drop table if exists purchase;

create table purchase (
    id bigint primary key,
    cart_id uuid not null,
    customer_id uuid not null,
    email text,
    paid_at timestamptz not null,
    version bigint not null
);
