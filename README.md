# Simulación de Órbitas Planetarias

> **Proyecto de Java/Swing sobre los planetas y su órbita**  
> Simulación física N-cuerpos usando la ley de gravitación universal de Newton e integración numérica RK4.

---

## Funcionamiento

La simulación modela el Sistema Solar interior (Sol, Mercurio, Venus, Tierra, Marte y Júpiter) con datos astronómicos reales.

Cada paso de tiempo avanza la física mediante el integrador **Runge-Kutta de 4º orden (RK4)**, que resuelve el sistema de ecuaciones diferenciales ordinarias:

```
dx/dt = v
dv/dt = a(x, t)  →  a_i = Σ G·mⱼ / r²  ·  r̂ᵢⱼ
```

El HUD muestra el **drift de energía mecánica** en tiempo real como indicador de precisión numérica. Con RK4 se mantiene típicamente por debajo del `0.001%`.

**Controles:**

| Tecla | Acción |
|-------|--------|
| `↑`   | Aumentar velocidad de simulación |
| `↓`   | Reducir velocidad de simulación  |
| `+`   | Zoom in  |
| `-`   | Zoom out |

---

## Dependencias

| Dependencia | Versión | Uso |
|-------------|---------|-----|
| Java SE     | 21+     | Lenguaje base |
| Swing (JDK) | built-in | Renderizado gráfico |
| Maven       | 3.8+    | Gestión del proyecto |

No se requieren librerías externas. Toda la física y el renderizado están implementados desde cero.

---

## Estructura del proyecto

```
src/main/java/com/solarsim/
├── Main.java                  # Entrada, ventana Swing y game loop
├── model/
│   ├── Vector2D.java          # Álgebra vectorial 2D
│   └── Body.java              # Cuerpo celeste: posición, velocidad, estela
├── physics/
│   ├── GravityEngine.java     # RK4 + ley de gravitación universal de Newton
│   └── Simulation.java        # Setup del sistema solar con datos reales
└── ui/
    └── SimulationPanel.java   # Renderizado Swing + HUD de diagnóstico
```

---

## Problemas conocidos

- Las órbitas de planetas exteriores (más allá de Júpiter) requieren reducir el paso de tiempo `DT` para mayor precisión.
- La ventana no es redimensionable correctamente
- En resoluciones muy altas (>1080p), el tamaño de los planetas puede verse pequeño; ajustar `radius` en `Simulation.java`.

---

## Créditos

Creado por **[Glichardo](https://github.com/Glichardo)**  
Inspirado por webs didácticas de simulación física.

---

## Licencia

This project is licensed under the **MIT License**.

```
MIT License — feel free to use, modify and distribute.
```

---

## ¿Quieres contribuir?

Abre un **Issue** o haz un **fork** del repositorio.  
Las contribuciones son bienvenidas, especialmente:
- Añadir más planetas o lunas
- Implementar colisiones entre cuerpos
- Exportar datos orbitales a CSV
