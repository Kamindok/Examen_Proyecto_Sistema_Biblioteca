# Examen_Proyecto_Sistema_Biblioteca

Aplicación de escritorio desarrollada en **Java 21** y **JavaFX** bajo arquitectura **Modelo-Vista-Controlador (MVC)**, aplicando el patrón **DAO/Repository** y persistencia relacional en **MySQL**.

Proyecto correspondiente a la **Evaluación Final Transversal (EFT)** de la asignatura **Programación Orientada a Objetos (DSY1102)**.

## Integrantes del Equipo
* **Benjamín Omar Cerda Clavero** (Usuario GitHub: `Rotzius`)
* **Benjamín Ignacio Cardenar Adaos** (Usuario GitHub: `Srh4d3s`)

## Descripción del Caso de Negocio

**Biblioteca Comunitaria "Biblio DB" administra el catálogo de materiales bibliográficos y su asignación a socios registrados. Debido a que el registro previo se realizaba de forma manual, existían problemas de códigos duplicados, pérdida de trazabilidad sobre el estado de los ejemplares y errores al calcular garantías o valores de reposición según el tipo de material.

La solución centraliza el inventario bibliográfico y el registro de socios en una base de datos relacional **MySQL**, permitiendo realizar operaciones CRUD completas, búsquedas dinámicas en tiempo real y control estricto de reglas de negocio.

---
## Especificación Técnica del Modelo (Condiciones C1 – C8)

* **Variantes Aplicadas:**
  * **Regla de Negocio (R1 — Avance de estado secuencial):** El estado de un material solo puede avanzar al siguiente nivel en el orden establecido (`DISPONIBLE` $\rightarrow$ `PRESTADO` $\rightarrow$ `EN_RESTAURACION` $\rightarrow$ `RETIRADO`). Un material en estado `RETIRADO` no puede editarse ni eliminarse.
  * **Requisito de Interfaz (I3 — Filtro por tipo combinado):** Selector en la vista principal (`Todos`, `Libro`, `Revista`) que opera en conjunto con el campo de búsqueda en tiempo real (RF3) por código de material o RUT/nombre del socio.
* **C1 — Elemento Principal y Tipos (Herencia y Clase Abstracta):**
  * **Clase Abstracta `MaterialBibliografico`:** Define los atributos comunes `codigo` (String único, no editable), `titulo` (String obligatorio), `autor` (String obligatorio), `anioPublicacion` (int entre 1900 y 2026), `estado` (`EstadoMaterial`) y `socioAsignado` (`Miembro`).
  * **Subclase `Libro` (3 atributos propios):** `isbn` (String de 13 dígitos), `numeroPaginas` (int entre 10 y 3.000) y `genero` lista cerrada (`NOVELA`, `TECNICO`, `HISTORIA`, `CIENCIA`, `POESIA`).
  * **Subclase `Revista` (2 atributos propios):** `numeroEdicion` (int entre 1 y 999) y `periodicidad` lista cerrada (`SEMANAL`, `MENSUAL`, `TRIMESTRAL`).
* **C2 — Valor Calculado por Tipo (Polimorfismo):**
  * Método polimórfico `calcularValorReferencia()` (valor de garantía/reposición estimada en CLP):
    * **`Libro`:** Base de `$5.000` + `$15` por cada página (más un recargo de `$3.000` si es género `TECNICO`).
    * **`Revista`:** Base de `$2.500` + `$1.000` si es `TRIMESTRAL` o `$500` si es `MENSUAL`.
* **C3 — Comportamiento Común (Interfaz):**
  * Interfaz **`Catalogable`**, implementada por `MaterialBibliografico` y especializada en sus subclases para estandarizar `String generarFichaResumen()` y `boolean puedeAvanzarEstado()`.
* **C4 — Entidad Relacionada (Colaboración 1:N):**
  * **`Miembro` (Socio de Biblioteca):** `rut` (String validado con formato `12345678-9`, clave primaria), `nombreCompleto` (String obligatorio), `telefono` (String de 9 dígitos) y `email` (String con formato válido). Un socio puede tener múltiples materiales bibliográficos asociados (1:N).
* **C5 — Identificador Único (Validación de Formato):**
  * Código de material con formato **`LIB-0001`** o **`REV-0001`** (expresión regular `^[A-Z]{3}-\d{4}$`). No se repite en la base de datos y queda bloqueado (no editable) una vez registrado. Ejemplos válidos: `LIB-0104`, `REV-0025`.
* **C6 — Estado (Lista Cerrada Ordenada):**
  * Enumeración **`EstadoMaterial`** con 4 estados en orden estricto: **`DISPONIBLE`** $\rightarrow$ **`PRESTADO`** $\rightarrow$ **`EN_RESTAURACION`** $\rightarrow$ **`RETIRADO`**. Todo material nuevo se registra obligatoriamente en `DISPONIBLE`.
* **C7 — Validaciones y Manejo de Excepciones:**
  * Uso de la excepción personalizada `ValidacionException` y manejo controlado de `SQLException`: ningún campo obligatorio queda vacío, los valores numéricos (`anioPublicacion`, `numeroPaginas`, `numeroEdicion`) validan sus rangos, las listas cerradas usan `ComboBox` tipados y tanto el código del material como el RUT del socio validan su formato antes de persistir, mostrando alertas descriptivas con el campo exacto a corregir.
* **C8 — Datos Ficticios y Caso Original:**
  * Todos los registros iniciales de socios y materiales corresponden a datos ficticios creados exclusivamente para este dominio de biblioteca, sin uso de datos personales reales ni servicios externos.
---

## Arquitectura del Proyecto

```text
Examen-Proyecto-Biblioteca/
├── .gitignore
├── README.md
├── pom.xml
├── database/
│   └── script_bibliodb.sql
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java
        │   └── cl/duoc/bibliodb/
        │       └── MainApp.java
        └── resources/
            └── cl/duoc/bibliodb/
                ├── view/
                └── css/
