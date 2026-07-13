-- ============================================
-- Pharmacy Management System – Database Setup
-- Clean SQL Formatting (Oracle Compatible)
-- ============================================

-- Drop tables (ignore errors)
begin
   execute immediate 'drop table bill_items cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table bills cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table prescription_items cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table prescriptions cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table medicines cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table medicine_categories cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table customers cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table suppliers cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table users cascade constraints';
exception
   when others then
      null;
end;
/
begin
   execute immediate 'drop table audit_logs cascade constraints';
exception
   when others then
      null;
end;
/

-- ============================================
-- Users
-- ============================================
create table users (
   id       number primary key,
   username varchar2(50) unique not null,
   password varchar2(100) not null,
   role     varchar2(20) not null
);

-- ============================================
-- Medicine Categories
-- ============================================
create table medicine_categories (
   id   varchar2(10) primary key,
   name varchar2(100) not null
);

-- ============================================
-- Medicines
-- ============================================
create table medicines (
   id             varchar2(10) primary key,
   name           varchar2(100) not null,
   category_id    varchar2(10),
   price          number(10,2) not null,
   stock_quantity number not null,
   medicine_type  varchar2(20) default 'General',
   constraint fk_medicine_category foreign key ( category_id )
      references medicine_categories ( id )
);

-- ============================================
-- Customers
-- ============================================
create table customers (
   id          varchar2(10) primary key,
   name        varchar2(100) not null,
   phone       varchar2(15),
   street      varchar2(100),
   city        varchar2(50),
   state       varchar2(50),
   postal_code varchar2(20)
);

-- ============================================
-- Suppliers
-- ============================================
create table suppliers (
   id             varchar2(10) primary key,
   name           varchar2(100) not null,
   contact_number varchar2(15) not null,
   city           varchar2(50) not null
);

-- ============================================
-- Prescriptions
-- ============================================
create table prescriptions (
   id                varchar2(10) primary key,
   customer_id       varchar2(10),
   doctor_name       varchar2(100),
   prescription_date date,
   constraint fk_prescription_customer foreign key ( customer_id )
      references customers ( id )
);

-- ============================================
-- Prescription Items
-- ============================================
create table prescription_items (
   id                  varchar2(10) primary key,
   prescription_id     varchar2(10),
   medicine_id         varchar2(10),
   quantity            number,
   dosage_instructions varchar2(200),
   constraint fk_presc_item_prescription foreign key ( prescription_id )
      references prescriptions ( id ),
   constraint fk_presc_item_medicine foreign key ( medicine_id )
      references medicines ( id )
);

-- ============================================
-- Bills
-- ============================================
create table bills (
   id           varchar2(10) primary key,
   customer_id  varchar2(10),
   bill_date    date,
   total_amount number(10,2),
   constraint fk_bill_customer foreign key ( customer_id )
      references customers ( id )
);

-- ============================================
-- Bill Items
-- ============================================
create table bill_items (
   id          varchar2(10) primary key,
   bill_id     varchar2(10),
   medicine_id varchar2(10),
   quantity    number,
   price       number(10,2),
   constraint fk_bill_item_bill foreign key ( bill_id )
      references bills ( id ),
   constraint fk_bill_item_medicine foreign key ( medicine_id )
      references medicines ( id )
);

-- ============================================
-- Audit Logs
-- ============================================
create table audit_logs (
   log_id        number generated by default as identity primary key,
   action        varchar2(255),
   performed_by  varchar2(50),
   log_timestamp timestamp
);

-- ============================================
-- Sample Data
-- ============================================

-- Users
insert into users (
   id,
   username,
   password,
   role
) values ( 1,
           'admin',
           'admin123',
           'admin' );

insert into users (
   id,
   username,
   password,
   role
) values ( 2,
           'pharmacist',
           'pharma123',
           'pharmacist' );

-- Medicine Categories
insert into medicine_categories (
   id,
   name
) values ( 'CAT01',
           'Antibiotics' );

insert into medicine_categories (
   id,
   name
) values ( 'CAT02',
           'Pain Relief' );

insert into medicine_categories (
   id,
   name
) values ( 'CAT03',
           'Vitamins' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT04',
           'Allergy Relief' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT06',
           'Digestive Health' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT07',
           'Skin Care' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT08',
           'Heart Care' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT09',
           'Diabetes Care' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT10',
           'Eye Care' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT11',
           'Pain Killers' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT12',
           'Kids Medicines' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT13',
           'Immune Boosters' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT14',
           'Herbal Medicines' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT17',
           'Energy Supplements' );
insert into medicine_categories (
   id,
   name
) values ( 'CAT18',
           'Mental Health' );


-- Medicines
insert into medicines (
   id,
   name,
   category_id,
   price,
   stock_quantity
) values ( 'MED01',
           'Amoxicillin 500mg',
           'CAT01',
           15.99,
           100 );

insert into medicines (
   id,
   name,
   category_id,
   price,
   stock_quantity
) values ( 'MED02',
           'Paracetamol 500mg',
           'CAT02',
           5.99,
           200 );

insert into medicines (
   id,
   name,
   category_id,
   price,
   stock_quantity
) values ( 'MED03',
           'Vitamin C 1000mg',
           'CAT03',
           12.50,
           150 );
insert into medicines values ( 'MED04',
                               'Cetirizine 10mg',
                               'CAT04',
                               7.50,
                               180 );
insert into medicines values ( 'MED05',
                               'Cough Syrup 120ml',
                               'CAT05',
                               8.99,
                               220 );
insert into medicines values ( 'MED06',
                               'Ibuprofen 400mg',
                               'CAT02',
                               6.75,
                               250 );
insert into medicines values ( 'MED07',
                               'Omeprazole 20mg',
                               'CAT06',
                               9.49,
                               140 );
insert into medicines values ( 'MED08',
                               'Skin Healing Cream',
                               'CAT07',
                               11.99,
                               90 );
insert into medicines values ( 'MED09',
                               'Aspirin 75mg',
                               'CAT08',
                               5.50,
                               200 );
insert into medicines values ( 'MED10',
                               'Insulin Pen',
                               'CAT09',
                               25.99,
                               60 );
insert into medicines values ( 'MED11',
                               'Eye Drops Refresh',
                               'CAT10',
                               6.99,
                               130 );
insert into medicines values ( 'MED12',
                               'Kids Syrup 60ml',
                               'CAT12',
                               4.50,
                               170 );
insert into medicines values ( 'MED13',
                               'Multivitamin Tablets',
                               'CAT13',
                               14.99,
                               150 );
insert into medicines values ( 'MED14',
                               'Herbal Cough Tea',
                               'CAT14',
                               9.25,
                               80 );
insert into medicines values ( 'MED15',
                               'Women Calcium Tablets',
                               'CAT15',
                               18.20,
                               140 );
insert into medicines values ( 'MED16',
                               'Men Energy Booster',
                               'CAT16',
                               22.45,
                               110 );
insert into medicines values ( 'MED17',
                               'Electrolyte Powder',
                               'CAT17',
                               12.00,
                               95 );
insert into medicines values ( 'MED18',
                               'Anti-Stress Tablets',
                               'CAT18',
                               16.50,
                               70 );

-- Customers
insert into customers (
   id,
   name,
   phone,
   street,
   city,
   state,
   postal_code
) values ( 'CUST01',
           'John Doe',
           '555-0101',
           '123 Main St',
           'Springfield',
           'IL',
           '62701' );

insert into customers (
   id,
   name,
   phone,
   street,
   city,
   state,
   postal_code
) values ( 'CUST02',
           'Jane Smith',
           '555-0102',
           '456 Oak Ave',
           'Springfield',
           'IL',
           '62702' );
insert into customers values ( 'CUST03',
                               'Michael Johnson',
                               '555-0103',
                               '789 Pine St',
                               'Chicago',
                               'IL',
                               '60601' );
insert into customers values ( 'CUST04',
                               'Emily Davis',
                               '555-0104',
                               '101 Elm St',
                               'Chicago',
                               'IL',
                               '60602' );
insert into customers values ( 'CUST05',
                               'Robert Brown',
                               '555-0105',
                               '202 Maple St',
                               'Houston',
                               'TX',
                               '77001' );
insert into customers values ( 'CUST06',
                               'Linda Taylor',
                               '555-0106',
                               '303 Cedar St',
                               'Houston',
                               'TX',
                               '77002' );
insert into customers values ( 'CUST07',
                               'David Wilson',
                               '555-0107',
                               '404 Birch St',
                               'Phoenix',
                               'AZ',
                               '85001' );
insert into customers values ( 'CUST08',
                               'Sarah Miller',
                               '555-0108',
                               '505 Aspen St',
                               'Phoenix',
                               'AZ',
                               '85002' );
insert into customers values ( 'CUST09',
                               'James Anderson',
                               '555-0109',
                               '606 Walnut St',
                               'Miami',
                               'FL',
                               '33101' );
insert into customers values ( 'CUST10',
                               'Jessica Thomas',
                               '555-0110',
                               '707 Willow St',
                               'Miami',
                               'FL',
                               '33102' );
insert into customers values ( 'CUST11',
                               'Daniel Martinez',
                               '555-0111',
                               '808 Hickory St',
                               'Boston',
                               'MA',
                               '02101' );
insert into customers values ( 'CUST12',
                               'Nancy Garcia',
                               '555-0112',
                               '909 Poplar St',
                               'Boston',
                               'MA',
                               '02102' );
insert into customers values ( 'CUST13',
                               'George Clark',
                               '555-0113',
                               '111 Spruce St',
                               'Denver',
                               'CO',
                               '80012' );
insert into customers values ( 'CUST14',
                               'Barbara Lewis',
                               '555-0114',
                               '222 Chestnut St',
                               'Denver',
                               'CO',
                               '80013' );
insert into customers values ( 'CUST15',
                               'Kevin Lee',
                               '555-0115',
                               '333 Fir St',
                               'Seattle',
                               'WA',
                               '98101' );
insert into customers values ( 'CUST16',
                               'Olivia Walker',
                               '555-0116',
                               '444 Redwood St',
                               'Seattle',
                               'WA',
                               '98102' );
insert into customers values ( 'CUST17',
                               'Henry Hall',
                               '555-0117',
                               '555 Cypress St',
                               'Atlanta',
                               'GA',
                               '30301' );


create table suppliers (
   id             varchar2(10) primary key,
   name           varchar2(100) not null,
   contact_number varchar2(15) not null,
   city           varchar2(50) not null
);insert into suppliers (
   id,
   name,
   contact_number,
   city
) values ( 'SUP01',
           'MediSupply Inc',
           '555-1001',
           'Lahore' );

insert into suppliers (
   id,
   name,
   contact_number,
   city
) values ( 'SUP02',
           'HealthCare Distributors',
           '555-1002',
           'Karachi' );

insert into suppliers (
   id,
   name,
   contact_number,
   city
) values ( 'SUP03',
           'Pharma Supplies Ltd',
           '555-1003',
           'Islamabad' );



-- Suppliers
insert into suppliers (
   id,
   name,
   contact_number,
   city
) values ( 'SUP01',
           'MediSupply Inc',
           '555-1001',
           'Lahore' );

insert into suppliers (
   id,
   name,
   contact_number,
   city
) values ( 'SUP02',
           'HealthCare Distributors',
           '555-1002',
           'Karachi' );

insert into suppliers (
   id,
   name,
   contact_number,
   city
) values ( 'SUP03',
           'Pharma Supplies Ltd',
           '555-1003',
           'Islamabad' );

insert into suppliers values ( 'SUP04',
                               'Global Medics',
                               '555-1004',
                               'Rawalpindi' );
insert into suppliers values ( 'SUP05',
                               'LifeLine Pharma',
                               '555-1005',
                               'Faisalabad' );
insert into suppliers values ( 'SUP06',
                               'City Pharma House',
                               '555-1006',
                               'Multan' );
insert into suppliers values ( 'SUP07',
                               'Universal Distributors',
                               '555-1007',
                               'Peshawar' );
insert into suppliers values ( 'SUP08',
                               'Prime Health Suppliers',
                               '555-1008',
                               'Quetta' );
insert into suppliers values ( 'SUP09',
                               'MedEx Pakistan',
                               '555-1009',
                               'Hyderabad' );
insert into suppliers values ( 'SUP10',
                               'Pak Cure Pharma',
                               '555-1010',
                               'Sialkot' );
insert into suppliers values ( 'SUP11',
                               'Mega Health Traders',
                               '555-1011',
                               'Gujranwala' );
insert into suppliers values ( 'SUP12',
                               'GreenMed Distributors',
                               '555-1012',
                               'Bahawalpur' );
insert into suppliers values ( 'SUP13',
                               'City Life Pharma',
                               '555-1013',
                               'Sargodha' );
insert into suppliers values ( 'SUP14',
                               'HealFast Company',
                               '555-1014',
                               'Mirpur' );
insert into suppliers values ( 'SUP15',
                               'PureMed Pvt Ltd',
                               '555-1015',
                               'Abbottabad' );
insert into suppliers values ( 'SUP16',
                               'HealthPro Supplies',
                               '555-1016',
                               'Jhelum' );
insert into suppliers values ( 'SUP17',
                               'MediWorld Distribution',
                               '555-1017',
                               'Okara' );
insert into suppliers values ( 'SUP18',
                               'Advance Health Traders',
                               '555-1018',
                               'Sheikhupura' );


commit;

-- ============================================
-- Verify Row Counts
-- ============================================
select 'users' as table_name,
       count(*) as row_count
  from users
union all
select 'medicine_categories',
       count(*)
  from medicine_categories
union all
select 'medicines',
       count(*)
  from medicines
union all
select 'customers',
       count(*)
  from customers
union all
select 'suppliers',
       count(*)
  from suppliers;

exit;