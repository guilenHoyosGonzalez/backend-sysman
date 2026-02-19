#--- pasos para la inyecion del sql en oracle19c ----
1. descargue el proyecto y ubique el archivo en la ruta: 
2. abra la docker y corra el contener en este caso se utilizo oracle19c
3 abra la consola y corra los comandos en el siguiente orden 

1.1 docker cp C:\sysman\init.sql oracle19c:/home/init.sql
coloque el usuario, contrañse y BD

1.2 docker exec -it oracle19c sqlplus system/admin@//localhost:1521/orapdb1

1.3 ejecute el comando: @/home/init.sql

despues de crear la BD, del archivo init.sql

Monte el respositorio en inteliji, actualice las dependecias, y corra el proyecto-
 
