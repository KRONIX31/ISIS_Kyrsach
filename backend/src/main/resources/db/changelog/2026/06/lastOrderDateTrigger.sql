-- liquibase formatted sql

CREATE OR REPLACE FUNCTION set_last_order_date()
    RETURNS TRIGGER AS $$
BEGIN
    IF NEW.last_order_date IS NULL THEN
        NEW.last_order_date := NEW.registration_date;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_set_last_order_date
    BEFORE INSERT ON customers
    FOR EACH ROW
EXECUTE FUNCTION set_last_order_date();