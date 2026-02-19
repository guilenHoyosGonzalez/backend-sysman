-- Primero, eliminar tabla si existe (alternativa a CREATE OR REPLACE)
DROP TABLE tasks CASCADE CONSTRAINTS PURGE;

-- Crear tabla (sin OR REPLACE)
CREATE TABLE tasks (
    task_id     NUMBER PRIMARY KEY,
    title       VARCHAR2(100) NOT NULL,
    description VARCHAR2(4000),
    completed   NUMBER(1) DEFAULT 0,  
    created_at  TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at  TIMESTAMP
);

-- Secuencia
DECLARE
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count
    FROM user_sequences
    WHERE sequence_name = 'SEQ_TASKS_ID';  -- Nombre en mayúsculas
	
    IF v_count > 0 THEN
        EXECUTE IMMEDIATE 'DROP SEQUENCE seq_tasks_id';  -- SIN punto y coma
    END IF;

    EXECUTE IMMEDIATE 'CREATE SEQUENCE seq_tasks_id START WITH 1 INCREMENT BY 1';
END;
/

-- Trigger
CREATE OR REPLACE TRIGGER trg_tasks
BEFORE INSERT OR UPDATE ON tasks
FOR EACH ROW
BEGIN
    IF INSERTING THEN
        IF :NEW.task_id IS NULL THEN
            :NEW.task_id := seq_tasks_id.NEXTVAL;
        END IF;
        :NEW.created_at := SYSTIMESTAMP;  -- Usar SYSTIMESTAMP
    END IF;

    IF UPDATING THEN
        :NEW.updated_at := SYSTIMESTAMP;  -- Usar SYSTIMESTAMP
    END IF;
END;
/

-- Especificación del paquete
CREATE OR REPLACE PACKAGE task_pkg AS
    PROCEDURE get_all_tasks(p_cursor OUT SYS_REFCURSOR);
    PROCEDURE get_task_by_id(p_task_id IN NUMBER, p_cursor OUT SYS_REFCURSOR);
    PROCEDURE create_task(p_title IN VARCHAR2, p_description IN VARCHAR2, p_task_id OUT NUMBER);
    PROCEDURE update_task(p_task_id IN NUMBER, p_title IN VARCHAR2, p_description IN VARCHAR2, p_completed IN NUMBER);
    PROCEDURE delete_task(p_task_id IN NUMBER);
END task_pkg;
/

-- Cuerpo del paquete 
CREATE OR REPLACE PACKAGE BODY task_pkg AS

    PROCEDURE get_all_tasks(p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
        SELECT task_id, title, description, completed, created_at, updated_at
        FROM tasks
        ORDER BY created_at DESC;
    END get_all_tasks;

    PROCEDURE get_task_by_id(p_task_id IN NUMBER, p_cursor OUT SYS_REFCURSOR) IS
    BEGIN
        OPEN p_cursor FOR
        SELECT task_id, title, description, completed, created_at, updated_at
        FROM tasks
        WHERE task_id = p_task_id;
    END get_task_by_id;

    PROCEDURE create_task(
        p_title IN VARCHAR2, 
        p_description IN VARCHAR2, 
        p_task_id OUT NUMBER
    ) IS
    BEGIN
        INSERT INTO tasks (title, description)
        VALUES (p_title, p_description)
        RETURNING task_id INTO p_task_id;
        
        COMMIT;
    END create_task;

    PROCEDURE update_task(
        p_task_id IN NUMBER, 
        p_title IN VARCHAR2, 
        p_description IN VARCHAR2, 
        p_completed IN NUMBER
    ) IS
    BEGIN
        UPDATE tasks
        SET title = p_title,
            description = p_description,
            completed = p_completed,
            updated_at = SYSTIMESTAMP
        WHERE task_id = p_task_id;
        
        COMMIT;
    END update_task;

    PROCEDURE delete_task(p_task_id IN NUMBER) IS
    BEGIN
        DELETE FROM tasks WHERE task_id = p_task_id;
        COMMIT;
    END delete_task;

END task_pkg;
/

-- Verificar que todo está bien
SELECT object_name, object_type 
FROM user_objects 
WHERE object_name IN ('TASKS', 'SEQ_TASKS_ID', 'TRG_TASKS', 'TASK_PKG')
ORDER BY object_type;