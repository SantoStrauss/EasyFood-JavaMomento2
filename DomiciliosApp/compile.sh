#!/bin/bash

# Script de compilación para el proyecto DomiciliosApp
# Java 21 - Amazon Corretto JDK

echo "🔨 Compilando Sistema de Gestión de Domicilios..."
echo ""

# Crear directorio de salida
mkdir -p bin

# Compilar todos los archivos Java
echo "📦 Compilando archivos Java..."
javac -d bin \
    src/Main.java \
    src/domain/entities/*.java \
    src/domain/enums/*.java \
    src/domain/exceptions/*.java \
    src/repository/*.java \
    src/service/*.java \
    src/controller/*.java \
    src/utils/*.java

# Verificar si la compilación fue exitosa
if [ $? -eq 0 ]; then
    echo "✅ Compilación exitosa"
    echo ""
    echo "🚀 Para ejecutar el proyecto:"
    echo "   cd bin"
    echo "   java Main"
else
    echo "❌ Error en la compilación"
    exit 1
fi
