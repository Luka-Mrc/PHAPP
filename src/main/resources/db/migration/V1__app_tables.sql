create table poker_sessions (
    id varchar(36) primary key,
    name varchar(120) not null,
    description varchar(500),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table app_runs (
    id varchar(36) primary key,
    session_id varchar(36) not null,
    run_type varchar(20) not null,
    label varchar(160),
    request_json text not null,
    response_json text not null,
    applied_templates_json text not null,
    created_at timestamp with time zone not null,
    constraint fk_app_runs_session foreign key (session_id) references poker_sessions(id) on delete cascade
);

create index idx_app_runs_session_created on app_runs(session_id, created_at desc);
create index idx_app_runs_type_created on app_runs(run_type, created_at desc);

create table strategy_templates (
    id varchar(36) primary key,
    name varchar(160) not null,
    template_type varchar(48) not null,
    enabled boolean not null,
    template_value double precision not null,
    priority integer not null,
    description varchar(600),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create index idx_strategy_templates_enabled on strategy_templates(enabled, priority);
