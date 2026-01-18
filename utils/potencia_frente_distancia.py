import numpy as np
import matplotlib.pyplot as plt
plt.rcParams.update({'font.size': 12})

# Definir la función escalonada
def escalonada(x):
    if 0 <= x < 300:
        return 3
    elif 300 <= x < 600:
        return 2
    elif 600 <= x <= 1000:
        return 1
    else:
        return 0  # Valor por defecto fuera del rango especificado

# Crear un array de valores x
x = np.linspace(0, 1000, 1000)

# Aplicar la función escalonada a cada valor de x
y_escalonada = np.array([escalonada(xi) for xi in x])

# Definir la función lineal de 3 a 1
y_lineal = 3 - 2 * (x / 1000)

# Definir la función mixta
y_mixta = np.piecewise(x, [x < 300, x >= 300], [3, lambda x: 3 - 2 * ((x - 300) / 700)])

# Graficar la función escalonada
plt.figure(figsize=(10, 5))
plt.plot(x, y_escalonada, drawstyle='steps-post', linewidth=2)
plt.xlabel('Distancia al enemigo (píxeles)')
plt.ylabel('Potencia de disparo')
plt.ylim(0, 4)
plt.xticks(np.arange(0, 1100, 100))
plt.grid(True)
plt.xlim(0, 1000)
#plt.title('Función Escalonada')
plt.show()

# Graficar la función lineal de 3 a 1
plt.figure(figsize=(10, 5))
plt.plot(x, y_lineal, linewidth=2, color='orange')
plt.xlabel('Distancia al enemigo (píxeles)')
plt.ylabel('Potencia de disparo')
plt.ylim(0, 4)
plt.xticks(np.arange(0, 1100, 100))
plt.grid(True)
plt.xlim(0, 1000)
#plt.title('Función Lineal de 3 a 1')
plt.show()

# Graficar la función mixta
plt.figure(figsize=(10, 5))
plt.plot(x, y_mixta, linewidth=2)
plt.xlabel('Distancia al enemigo (píxeles)')
plt.ylabel('Potencia de disparo')
plt.ylim(0, 4)
plt.xticks(np.arange(0, 1100, 100))
plt.grid(True)
plt.xlim(0, 1000)
#plt.title('Función Mixta')
plt.show()

# Graficar la combinación de las tres funciones
plt.figure(figsize=(10, 5))
plt.plot(x, y_escalonada, drawstyle='steps-post', linewidth=2, label='Función escalonada')
plt.plot(x, y_lineal, linewidth=2, label='Función lineal')
plt.plot(x, y_mixta, linewidth=2, label='Función lineal mixta')
plt.xlabel('Distancia al enemigo (píxeles)')
plt.ylabel('Potencia de disparo')
plt.ylim(0, 4)
plt.xticks(np.arange(0, 1100, 100))
plt.grid(True)
plt.xlim(0, 1000)
plt.legend()
#plt.title('Combinación de las tres funciones')
plt.show()

# Graficar la combinación de las dos últimas funciones
plt.figure(figsize=(10, 5))
plt.plot(x, y_lineal, linewidth=2, label='Función lineal')
plt.plot(x, y_mixta, linewidth=2, label='Función lineal mixta')
plt.xlabel('Distancia al enemigo (píxeles)')
plt.ylabel('Potencia de disparo')
plt.ylim(0, 4)
plt.xticks(np.arange(0, 1100, 100))
plt.grid(True)
plt.xlim(0, 1000)
plt.legend()
#plt.title('Combinación de la función lineal y mixta')
plt.show()

