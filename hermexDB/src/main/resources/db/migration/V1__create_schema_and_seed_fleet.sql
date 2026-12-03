-- Esquema inicial da API e frota compatível com os IDs e preços do front-end Hermex.
CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE vehicles (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    subtitle VARCHAR(160),
    category VARCHAR(60) NOT NULL,
    passengers INTEGER NOT NULL CHECK (passengers > 0),
    luggage INTEGER NOT NULL CHECK (luggage >= 0),
    transmission VARCHAR(40) NOT NULL,
    price_per_day NUMERIC(10,2) NOT NULL CHECK (price_per_day >= 0),
    image VARCHAR(500) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE reservations (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    vehicle_id VARCHAR(64) NOT NULL REFERENCES vehicles(id),
    pickup_location VARCHAR(180) NOT NULL,
    return_location VARCHAR(180) NOT NULL,
    pickup_date DATE NOT NULL,
    return_date DATE NOT NULL,
    pickup_time TIME,
    return_time TIME,
    protection VARCHAR(20) NOT NULL CHECK (protection IN ('none','basic','standard','advanced')),
    vehicle_price_per_day NUMERIC(10,2) NOT NULL,
    protection_price_per_day NUMERIC(10,2) NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('CONFIRMED','CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_reservation_dates CHECK (return_date > pickup_date)
);
CREATE INDEX ix_reservations_vehicle_dates ON reservations(vehicle_id, pickup_date, return_date) WHERE status = 'CONFIRMED';
CREATE INDEX ix_reservations_user_created ON reservations(user_id, created_at DESC);

-- Catálogo de demonstração preserva os identificadores consumidos nas rotas /veiculo/:vehicleId.
INSERT INTO vehicles(id,name,subtitle,category,passengers,luggage,transmission,price_per_day,image) VALUES
('hb20','Hyundai HB20 1.0','Hatch Manual','Hatch',5,3,'Manual',150.00,'/images/vehicles/hb20.png'),
('honda-city','Honda City','Hatch Automático','Hatch',5,3,'Automático',195.00,'/images/vehicles/honda-city.png'),
('renegade','Jeep Renegade 1.3','Suv Automático','SUV',5,3,'Automático',230.00,'/images/vehicles/renegade.png'),
('fiat-cronos','Fiat Cronos','Sedan Manual','Sedan',5,3,'Manual',170.00,'/images/vehicles/fiat-cronos.png'),
('onix','Onix LTZ 1.0','Hatch Automático','Hatch',5,2,'Automático',175.00,'/images/vehicles/onix.png'),
('gm-spin','GM Spin 1.8','Minivan Automática 7 Lugares','Minivan',7,4,'Automático',320.00,'/images/vehicles/gm-spin.png'),
('vw-tcross','VW T-Cross 1.0 Turbo','Suv Automático','SUV',5,3,'Automático',240.00,'/images/vehicles/vw-tcross.png'),
('honda-city-sedan','Honda City Sedan AT','Intermediário Automático','Sedan',5,3,'Automático',210.00,'/images/vehicles/honda-city-sedan.png'),
('fiat-mobi','Fiat Mobi 1.0','Compacto com Ar','Compacto',5,2,'Manual',130.00,'/images/vehicles/fiat-mobi.png'),
('chevrolet-agile','Chevrolet Agile','Compacto Manual','Compacto',5,2,'Manual',120.00,'/images/vehicles/chevrolet-agile.png'),
('volvo-xc60','Volvo XC60','SUV Automático','SUV',5,4,'Automático',550.00,'/images/vehicles/volvo-xc60.png'),
('honda-hrv','Honda HR-V','SUV Automático','SUV',5,3,'Automático',270.00,'/images/vehicles/honda-hrv.jpg'),
('nissan-skyline-r34','Nissan Skyline GT-R R34','Coupé Esportivo Manual','Esportivo',4,2,'Manual',2800.00,'/images/vehicles/nissan-skyline-r34.jpg'),
('toyota-supra-mk4','Toyota Supra Mk4','Coupé Esportivo Manual','Esportivo',4,2,'Manual',2400.00,'/images/vehicles/toyota-supra-mk4.jpg'),
('mitsubishi-eclipse-gsx','Mitsubishi Eclipse GSX','Coupé Esportivo Manual','Esportivo',4,2,'Manual',1500.00,'/images/vehicles/mitsubishi-eclipse-gsx.jpg'),
('chevrolet-camaro-ss','Chevrolet Camaro SS','Esportivo Automático · Edição Pônei','Esportivo',4,2,'Automático',2000.00,'/images/vehicles/chevrolet-camaro-ss.jpg'),
('batmovel','Batmóvel','Para combater o crime em Gotham City','Temático',2,0,'Automático',4500.00,'/images/vehicles/batmovel.jpg'),
('mach-5','Mach 5','Caso queira vencer a Corrida Maluca','Temático',2,0,'Manual',4000.00,'/images/vehicles/mach-5.jpg'),
('vw-novo-fusca','Volkswagen Novo Fusca','Coupé 2.0 TSI Automático','Coupé',4,2,'Automático',350.00,'/images/vehicles/vw-novo-fusca.jpg'),
('vw-up','Volkswagen up!','Compacto 1.0 Manual','Compacto',5,2,'Manual',135.00,'/images/vehicles/vw-up.jpg'),
('fiat-uno-mille','Fiat Uno Mille','Compacto Manual · Escada no teto','Compacto',5,2,'Manual',110.00,'/images/vehicles/fiat-uno-mille.jpg'),
('sobrevivente-4x4','Sobrevivente 4×4','Para sobreviver ao apocalipse zumbi','Temático',5,3,'Automático',3200.00,'/images/vehicles/sobrevivente-4x4.jpg'),
('rolls-royce-silver-cloud','Rolls-Royce Silver Cloud III','Carro para recém-casados','Temático',4,3,'Automático',2200.00,'/images/vehicles/rolls-royce-silver-cloud.jpg'),
('tanque-cenografico','Tanque','Em caso de guerra, você vai precisar dele','Temático',2,0,'Manual',6500.00,'/images/vehicles/tanque-cenografico.jpg');
