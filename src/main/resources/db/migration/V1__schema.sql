create table opportunity (
  id varchar(10) primary key, name varchar(100) not null,
  unit_price bigint not null check (unit_price > 0), units_left int not null check (units_left >= 0),
  min_return int not null, max_return int not null, risk varchar(10) not null,
  lock_in_months int not null, exit_rule varchar(200) not null, risk_warning varchar(200) not null
);
