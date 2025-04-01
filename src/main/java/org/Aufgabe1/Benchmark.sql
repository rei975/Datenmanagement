CREATE OR REPLACE FUNCTION benchmark_api()
RETURNS TABLE (
    h_rows INT,
    attributes INT,
    sparsity FLOAT,
    table_size_h TEXT,
    table_size_v TEXT,
    queries_per_ms_h_i FLOAT,
    queries_per_ms_h_ii FLOAT,
    queries_per_ms_v_i FLOAT,
    queries_per_ms_v_ii FLOAT
) AS $$
DECLARE
    arr_H INT[] := ARRAY[1000, 2000, 4000]; -- ARRAY[1000, 2000, 4000, 8000, 16000, 32000];
    arr_A INT[] := ARRAY[5, 10, 15]; -- ARRAY[5, 10, 15, 20, 25, 30];
    arr_S FLOAT[];
    
    h_count INT;
    a_count INT;
    s_val FLOAT;
    
    rnd_oid INT;
    attr_nr INT;
    key TEXT;
    val TEXT;
    
    -- Timing variables
    start_time TIMESTAMP;
    end_time TIMESTAMP;
    total_time_1 FLOAT := 0;
    total_time_2 FLOAT := 0;
    total_time_3 FLOAT := 0;
    total_time_4 FLOAT := 0;
    
    -- Table sizes
    size_h TEXT;
    size_v TEXT;
BEGIN
    -- Initialize sparsity array
    arr_S := ARRAY[
        0.5335,  0.6701,  0.7667,  0.8351, 0.8834, 0.9175
    ];
    
    -- Loop through all configurations
    FOREACH h_count IN ARRAY arr_H LOOP
        FOREACH s_val IN ARRAY arr_S LOOP
            FOREACH a_count IN ARRAY arr_A LOOP
                -- Reset timers
                total_time_1 := 0;
                total_time_2 := 0;
                total_time_3 := 0;
                total_time_4 := 0;
                
                -- Create indexes (with IF NOT EXISTS to avoid errors)
                EXECUTE 'CREATE INDEX IF NOT EXISTS idx_v_all_oid ON v_all (oid)';
                EXECUTE 'CREATE INDEX IF NOT EXISTS idx_v_all_key ON v_all (key)';
                EXECUTE 'CREATE INDEX IF NOT EXISTS idx_v_all_val ON v_all (val)';
                EXECUTE 'CREATE INDEX IF NOT EXISTS idx_h_oid ON h (oid)';
                EXECUTE 'CLUSTER h USING idx_h_oid';
                
                -- Run 10 iterations with random parameters
                FOR i IN 1..10 LOOP
                    -- Get random oid
                    rnd_oid := floor(random() * h_count) + 1;
                    
                    -- Get random attribute
                    attr_nr := floor(random() * a_count) + 1;
                    key := 'a' || attr_nr;
                    
                    -- Get random value for this attribute
                    BEGIN
                        EXECUTE format('SELECT %I::TEXT FROM h WHERE %I IS NOT NULL ORDER BY random() LIMIT 1', key, key) INTO val;
                    EXCEPTION WHEN undefined_column THEN
                        -- Skip if column doesn't exist
                        CONTINUE;
                    END;
                    
                    -- Skip if no value found
                    IF val IS NULL THEN
                        CONTINUE;
                    END IF;
                    
                    -- Create index on horizontal column if needed
                    BEGIN
                        EXECUTE format('CREATE INDEX IF NOT EXISTS idx_h_%s ON h (%I)', key, key);
                    EXCEPTION WHEN undefined_column THEN
                        -- Skip if column doesn't exist
                        CONTINUE;
                    END;
                    
                    -- Benchmark horizontal query i: select * from h where oid = X
                    BEGIN
                        start_time := clock_timestamp();
                        PERFORM * FROM q_h_i(rnd_oid);
                        end_time := clock_timestamp();
                        total_time_1 := total_time_1 + extract(epoch FROM (end_time - start_time)) * 1000;
                    EXCEPTION WHEN OTHERS THEN
                        -- Skip if error occurs
                        total_time_1 := total_time_1 + 0;
                    END;
                    
                    -- Benchmark horizontal query ii: select oid from h where aX = Y
                    BEGIN
                        start_time := clock_timestamp();
                        PERFORM * FROM q_h_ii(key, val);
                        end_time := clock_timestamp();
                        total_time_2 := total_time_2 + extract(epoch FROM (end_time - start_time)) * 1000;
                    EXCEPTION WHEN OTHERS THEN
                        -- Skip if error occurs
                        total_time_2 := total_time_2 + 0;
                    END;
                    
                    -- Benchmark vertical query i: select * from v_all where oid = X
                    BEGIN
                        start_time := clock_timestamp();
                        PERFORM * FROM q_v_i(rnd_oid);
                        end_time := clock_timestamp();
                        total_time_3 := total_time_3 + extract(epoch FROM (end_time - start_time)) * 1000;
                    EXCEPTION WHEN OTHERS THEN
                        -- Skip if error occurs
                        total_time_3 := total_time_3 + 0;
                    END;
                    
                    -- Benchmark vertical query ii: select oid from v_all where key = aX and val = Y
                    BEGIN
                        start_time := clock_timestamp();
                        PERFORM * FROM q_v_ii(key, val);
                        end_time := clock_timestamp();
                        total_time_4 := total_time_4 + extract(epoch FROM (end_time - start_time)) * 1000;
                    EXCEPTION WHEN OTHERS THEN
                        -- Skip if error occurs
                        total_time_4 := total_time_4 + 0;
                    END;
                END LOOP;
                
                -- Get table sizes
                BEGIN
                    EXECUTE 'SELECT pg_size_pretty(pg_total_relation_size(''h''))' INTO size_h;
                EXCEPTION WHEN OTHERS THEN
                    size_h := 'N/A';
                END;
                
                BEGIN
                    EXECUTE 'SELECT pg_size_pretty(pg_total_relation_size(''v_all''))' INTO size_v;
                EXCEPTION WHEN OTHERS THEN
                    size_v := 'N/A';
                END;
                
                -- Return results for this configuration (only if we have valid data)
                IF total_time_1 > 0 AND total_time_2 > 0 AND total_time_3 > 0 AND total_time_4 > 0 THEN
                    RETURN QUERY
                    SELECT 
                        h_count::INT,
                        a_count::INT,
                        s_val::FLOAT,
                        size_h::TEXT,
                        size_v::TEXT,
                        (10.0 / NULLIF(total_time_1, 0))::FLOAT,  -- queries/ms for h_i
                        (10.0 / NULLIF(total_time_2, 0))::FLOAT,  -- queries/ms for h_ii
                        (10.0 / NULLIF(total_time_3, 0))::FLOAT,  -- queries/ms for v_i
                        (10.0 / NULLIF(total_time_4, 0))::FLOAT;  -- queries/ms for v_ii
                END IF;
            END LOOP;
        END LOOP;
    END LOOP;
    
    RETURN;
END;
$$ LANGUAGE plpgsql;

select * from benchmark_api();