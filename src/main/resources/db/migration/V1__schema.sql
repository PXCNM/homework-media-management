create table users (
    id bigint generated always as identity primary key,
    name varchar(64) not null
);

create table article (
    id bigint generated always as identity primary key,
    author_id bigint not null references users(id),
    title varchar(128) not null,
    contents text not null,
    publish_date date not null
);

create table video (
    id bigint generated always as identity primary key,
    title varchar(128) not null,
    url text not null,
    duration integer not null check (duration > 0)
);

create table podcast (
    id bigint generated always as identity primary key,
    title varchar(128) not null
);

create table podcast_episode (
    id bigint generated always as identity primary key,
    podcast_id bigint not null references podcast(id) on delete cascade,
    episode_number integer not null check (episode_number > 0),
    title varchar(128) not null,
    audio_url text not null,
    duration integer not null check (duration > 0),
    unique (podcast_id, episode_number)
);
