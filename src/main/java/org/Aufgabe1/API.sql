-- 1. Funktionen für die horizontale Darstellung
CREATE OR REPLACE FUNCTION q_h_i(oid_param INT)
RETURNS SETOF h AS $$
BEGIN
    RETURN QUERY
    SELECT * FROM h
    WHERE h.oid = oid_param;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION q_h_ii(attr_name VARCHAR, attr_value VARCHAR)
RETURNS TABLE (oid INT) AS $$
BEGIN
    RETURN QUERY
    EXECUTE format('SELECT h.oid FROM h WHERE %I = %L', attr_name, attr_value);
END;
$$ LANGUAGE plpgsql;

-- 2. Funktionen für die vertikale Darstellung
CREATE OR REPLACE FUNCTION q_v_i(oid_param INT)
RETURNS SETOF h_view AS $$
BEGIN
    RETURN QUERY
    SELECT * FROM h_view
    WHERE h_view.oid = oid_param;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION q_v_ii(key_param VARCHAR, val_param VARCHAR)
RETURNS TABLE (oid INT) AS $$
BEGIN
    RETURN QUERY
    EXECUTE format('SELECT h_view.oid FROM h_view WHERE %I = %L', key_param, val_param);
END;
$$ LANGUAGE plpgsql;