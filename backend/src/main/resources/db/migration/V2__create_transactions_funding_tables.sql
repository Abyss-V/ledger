CREATE TABLE transactions(
    id UUID PRIMARY KEY,
    sender UUID NOT NULL,
    receiver UUID NOT NULL,
    idempotency_key UUID NOT NULL,
    amount decimal NOT NULL CHECK ( amount > 0 ),
    description varchar(255) NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    UNIQUE(sender,idempotency_key),
    CONSTRAINT fk_transaction_sender
     FOREIGN KEY (sender)
     REFERENCES users(id)
     ON DELETE RESTRICT,
    CONSTRAINT fk_transaction_receiver
     FOREIGN KEY (receiver)
     REFERENCES users(id)
     ON DELETE RESTRICT,
    CONSTRAINT check_self_transfer check ( sender <> receiver )
);
create table funding
(
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    amount decimal NOT NULL check ( amount > 0 ),
    idempotency_key UUID NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    UNIQUE(user_id,idempotency_key),
    CONSTRAINT fk_funding_users
    FOREIGN KEY (user_id)
     REFERENCES users(id)
     ON DELETE RESTRICT
);