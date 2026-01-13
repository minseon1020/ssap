DECLARE
  v_cnt number;
BEGIN
  SELECT count(*) INTO v_cnt
  FROM user_tab_columns
  WHERE table_name = 'CUST_SYS'
  AND column_name = 'SYS_NAME';

  IF v_cnt = 0 THEN
    EXECUTE IMMEDIATE 'ALTER TABLE CUST_SYS ADD (SYS_NAME VARCHAR2(100))';
  END IF;
END;
/
EXIT;
