CREATE TABLE wallets
(
    id UUID PRIMARY KEY ,
    wallet_card_number UUID NOT NULL,
    amount decimal NOT NULL default 0   check ( amount >= 0 ) ,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    UNIQUE(wallet_card_number)
);
CREATE table users(
    id UUID PRIMARY KEY ,
    username varchar(255) not null ,
    email varchar(255) not null ,
    adresse varchar(255) not null,
    number varchar(255) not null,
    role varchar(255) not null default('user'),
    wallet_id UUID NOT NULL,
    password varchar(255) not null,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    unique(username),
    unique(email),
    unique(number),
    CONSTRAINT  fk_user_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES  wallets(id) ON DELETE RESTRICT,
    UNIQUE(wallet_id)
);
