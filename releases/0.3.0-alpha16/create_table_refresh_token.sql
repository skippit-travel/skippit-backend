create table skp_refresh_token
(
    token text not null primary key,
    expiration timestamp not null,
    user_fk bigint constraint fk_user references skp_user
);

create index refresh_token_token_idx
    on skp_refresh_token (token);

create index refresh_token_user_fk_idx
    on skp_refresh_token (user_fk);

create sequence skp_refresh_token_seq
    increment by 50;