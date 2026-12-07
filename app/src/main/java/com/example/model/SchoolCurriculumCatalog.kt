package com.example.model

data class SchoolTopic(
    val id: String,
    val subject: String,
    val title: String,
    val isSecondary: Boolean,
    val explainSteps: List<String>
)

data class CpuClassmate(
    val id: String,
    val name: String,
    val elementType: AquaElementType,
    val hueShift: Float,
    val isSecondary: Boolean,
    val gradeLabel: String,
    val traitLabel: String,
    val inviteLine: String
)

object SchoolCurriculumCatalog {

    private val elementaryBanks: Map<String, List<Pair<String, String>>> = mapOf(
        "Matemáticas Marinas" to listOf(
            "Suma de Burbujas" to "Combinar grupos de perlas para hallar el total en el arrecife.",
            "Resta de Corales" to "Calcular cuántas conchas quedan al repartirlas entre amigos.",
            "Tablas del 2 y del 3" to "Contar pares y tríos de burbujas en fila ordenada.",
            "Tablas del 4 y del 5" to "Multiplicar estrellas de mar por sus 5 brazos brillantes.",
            "Tablas del 6 al 9" to "Usar patrones simétricos de olas para multiplicar rápido.",
            "Fracciones de Alga" to "Dividir un pastel de algas en mitades, tercios y cuartos.",
            "Geometría de Conchas" to "Reconocer círculos, triángulos y hexágonos en el fondo marino.",
            "Perímetro del Santuario" to "Sumar la medida de cada pared de cristal del hogar.",
            "Área de la Pecera" to "Multiplicar base por altura para medir espacio habitable.",
            "Números Romanos Antiguos" to "Leer inscripciones I, V, X, L, C en ruinas sumergidas.",
            "División Equitativa" to "Repartir AcuaGotas exactamente entre los compañeros.",
            "Gráficas de Peces" to "Representar poblaciones marinas con barras coloridas.",
            "Simetría de Estrellas" to "Trazar ejes espejo en medusas y corales.",
            "Medidas de Litros y Mililitros" to "Medir la hidratación perfecta en probetas Aero."
        ),
        "Biología Oceánica" to listOf(
            "Fotosíntesis de Algas" to "Cómo las plantas marinas crean oxígeno con luz solar.",
            "Ciclo de Vida del Coral" to "De pequeña larva nadadora a gran arrecife constructor.",
            "Bioluminiscencia Básica" to "Proteínas que brillan como linternas en zonas abisales.",
            "Respiración Branquial" to "Intercambio de oxígeno disuelto en corrientes limpias.",
            "Cadena Alimenticia Marina" to "Equilibrio entre fitoplancton, peces pequeños y guardianes.",
            "Camuflaje del Pulpo" to "Células cromatóforas que copian texturas de rocas.",
            "Migración de Tortugas" to "Uso del campo magnético terrestre para volver a casa.",
            "Canto y Ecolocalización" to "Ondas sonoras para explorar arrecifes en la oscuridad.",
            "Simbiosis Payaso-Anémona" to "Cooperación mutua entre dos especies amigas.",
            "Ecosistema de Manglares" to "Raíces protectoras que sirven de guardería marina.",
            "Tipos de Plancton" to "Microorganismos flotantes que alimentan al océano.",
            "Caparazones de Calcio" to "Minerales marinos que protegen a cangrejos y caracoles.",
            "Regeneración de Estrellas" to "Capacidad celular asombrosa para sanar extremidades.",
            "Zonas de Profundidad" to "Diferencias entre zona fótica iluminada y zona abisal."
        ),
        "Física de Burbujas" to listOf(
            "Flotabilidad de Arquímedes" to "Por qué los cuerpos con aire suben hacia la superficie.",
            "Tensión Superficial" to "La película elástica invisible que redondea cada burbuja.",
            "Refracción de la Luz" to "Arcoíris creados cuando la luz solar atraviesa gotas.",
            "Corrientes de Convección" to "El agua tibia sube mientras el agua fría desciende.",
            "Presión Hidrostática" to "Cómo aumenta la fuerza del agua a mayor profundidad.",
            "Ondas y Olas" to "Energía viajando sin desplazar permanentemente el agua.",
            "Sonido Bajo el Agua" to "Las ondas acústicas viajan 4 veces más rápido en el mar.",
            "Capilaridad Líquida" to "El ascenso del agua a través de finos poros de coral.",
            "Estados del Agua" to "Hielo sólido glaciar, agua líquida y vapor aero.",
            "Magnetismo y Brújulas" to "Polos magnéticos que guían viajes submarinos.",
            "Fuerza de Empuje" to "Impulso con aletas para vencer la resistencia del fluido.",
            "Fricción Hidrodinámica" to "Formas suaves de gota que reducen el frenado.",
            "Péndulo Acuático" to "Oscilaciones rítmicas amortiguadas por el agua.",
            "Electricidad Estática Segura" to "Chispas suaves estudiadas en burbujas Volt."
        ),
        "Historia de los Corales" to listOf(
            "Primeras Civilizaciones Cristal" to "Ciudades antiguas construidas con vidrio oceánico.",
            "Rutas de Comercio de Perlas" to "Intercambios pacíficos entre bahías del norte y sur.",
            "Crónicas de los Navegantes" to "Mapas dibujados sobre conchas nacaradas.",
            "Invención del Domo Aero" to "Arquitectura transparente para vivir bajo el mar.",
            "Festival de las Mareas" to "Tradición anual que celebra la unión de los elementos.",
            "Los Ocho Sabios Elementales" to "Origen de Gotita, Coral, Abisal, Aero, Volt, Glaciar, Solar y Cosmos.",
            "Biblioteca Sumergida" to "Conservación de pergaminos sellados en cápsulas.",
            "Faro de Bioluminiscencia" to "Torre antigua que guiaba a crías perdidas.",
            "Tratado del Arrecife Limpio" to "Pacto histórico contra la contaminación oceánica.",
            "Arquitectura en Espiral" to "Inspiración en caracolas para construir escuelas.",
            "Relojes de Arena Salina" to "Cómo se medía el tiempo antes del Crono-Calendario.",
            "Puentes de Burbuja" to "Túneles flotantes de transporte público escolar.",
            "Museo de Fósiles Marinos" to "Huellas de ammonites preservadas en roca.",
            "Día de la Eclosión" to "Celebración dedicada a las nuevas generaciones."
        ),
        "Ecología Aero" to listOf(
            "Cuidado del Agua Pura" to "Evitar residuos que enturbien los santuarios.",
            "Reciclaje de Plásticos" to "Transformar desechos en cristal Aero reutilizable.",
            "Energía Solar Marina" to "Paneles translúcidos que capturan luz bajo olas.",
            "Energía Mareomotriz" to "Turbinas suaves impulsadas por el vaivén de mareas.",
            "Protección de Arrecifes" to "Mantener temperatura estable para evitar blanqueamiento.",
            "Limpieza de Playas" to "Jornadas comunitarias para proteger a tortugas bebé.",
            "Huella Hídrica" to "Uso consciente y respetuoso de cada AcuaGota.",
            "Composta de Algas" to "Nutrientes orgánicos para jardines submarinos.",
            "Biodiversidad en Equilibrio" to "Cada especie pequeña cumple un rol insustituible.",
            "Refugios de Maternidad" to "Zonas tranquilas libres de ruido para huevos cristalinos.",
            "Jardines Verticales Marinos" to "Cultivo de algas purificadoras en domos.",
            "Agua Libre de Microplásticos" to "Filtros naturales con esponjas marinas.",
            "Clima y Corrientes Globales" to "El océano regula la temperatura de todo el planeta.",
            "Responsabilidad con Mascotas" to "Alimentar, lavar y dar cariño diario a cada criatura."
        ),
        "Arte Nacáreo" to listOf(
            "Teoría del Color Aero" to "Combinaciones brillantes de cian, menta y luz blanca.",
            "Reflejos en Vidrio" to "Dibujar destellos especulares en esferas húmedas.",
            "Escultura con Burbujas" to "Modelado efímero de figuras translucidas.",
            "Mosaicos de Concha" to "Patrones geométricos con fragmentos nacarados.",
            "Caligrafía Fluida" to "Trazos curvos que imitan corrientes marinas.",
            "Acuarela Submarina" to "Degradados suaves inspirados en arrecifes al alba.",
            "Diseño de Atuendos" to "Cómo combinar colores complementarios en moda marina.",
            "Origami de Papel Alga" to "Plegado tradicional de peces y barcos.",
            "Fotografía de Caústicas" to "Capturar redes de luz bailando sobre arena blanca.",
            "Grabado en Coral Fósil" to "Estampado simétrico con tintes vegetales.",
            "Iluminación Frutiger" to "Uso de brillos cristalinos y transparencias limpias.",
            "Bocetos de Criaturas" to "Proporciones tiernas de ojos grandes y cuerpos redondos.",
            "Vitrales de Arrecife" to "Ventanas coloridas que tiñen la luz del salón.",
            "Cerámica Marina" to "Vasijas lisas decoradas con motivos de olas."
        ),
        "Música de Ballenas" to listOf(
            "Ritmo y Compás 4/4" to "Marcar el pulso del océano con palmadas suaves.",
            "Escala Pentatónica" to "Notas armoniosas que suenan relajantes al instante.",
            "Canto de Jorobadas" to "Melodías largas que viajan kilómetros bajo el agua.",
            "Ocarina de Concha" to "Instrumento de viento tradicional del santuario.",
            "Dinámicas Piano y Forte" to "Cantar suave como brisa o fuerte como ola.",
            "Tambores de Agua" to "Percusión líquida creando ecos profundos.",
            "Lectura de Partituras" to "Reconocer negras, corcheas y silencios musicales.",
            "Armonía Coral" to "Unir dos o más voces en acordes brillantes.",
            "Sonidos Ambientales Zen" to "Escucha atenta para calmar el estrés y la prisa.",
            "Improvisación Melódica" to "Crear pequeñas canciones según el estado de ánimo.",
            "Arpa de Corrientes" to "Cuerdas vibrantes movidas por el flujo marino.",
            "Timbre de Instrumentos" to "Distinguir campanas cristalinas de flautas de coral.",
            "Danza Sincronizada" to "Mover aletas siguiendo tiempos musicales.",
            "Historia de la Ópera Marina" to "Grandes festivales acústicos en el anfiteatro."
        ),
        "Geografía Abisal" to listOf(
            "Océanos del Mundo" to "Ubicación y rasgos de Pacífico, Atlántico, Índico, Ártico y Antártico.",
            "Fosa de las Marianas" to "El punto más profundo y misterioso de la corteza oceánica.",
            "Gran Barrera de Coral" to "La estructura viva más extensa visible desde el espacio.",
            "Volcanes Submarinos" to "Fumarolas hidrotermales que crean islas nuevas.",
            "Atolones y Lagunas" to "Anillos coralinos rodeando aguas turquesas tranquilas.",
            "Icebergs y Glaciares" to "Reservas de agua dulce congelada flotando en polos.",
            "Estuarios y Deltas" to "Encuentro mágico entre ríos dulces y mar salado.",
            "Islas Bioluminiscentes" to "Bahías nocturnas iluminadas por dinoflagelados.",
            "Lectura de Coordenadas" to "Latitud y longitud para orientarse sin perderse.",
            "Relieve del Fondo Marino" to "Plataformas continentales, taludes y dorsales.",
            "Mareas Altas y Bajas" to "Influencia gravitatoria de la Luna sobre el mar.",
            "Vientos Alisios y Olas" to "Cómo la atmósfera impulsa las corrientes superficiales.",
            "Archipiélagos Tropicales" to "Cadenas de islas conectadas por arrecifes.",
            "Cañones Submarinos" to "Valles profundos tallados en el lecho marino."
        )
    )

    private val secondaryBanks: Map<String, List<Pair<String, String>>> = mapOf(
        "Álgebra Hidro-Dinámica" to listOf(
            "Ecuaciones Lineales de Flujo" to "Despejar incógnitas para equilibrar válvulas de presión.",
            "Sistemas de Dos Incógnitas" to "Sustitución e igualación en redes de tuberías Aero.",
            "Polinomios y Factorización" to "Descomponer expresiones complejas en factores simples.",
            "Funciones Cuadráticas" to "Modelar parábolas de salto en delfines y burbujas.",
            "Inecuaciones de Capacidad" to "Definir rangos seguros de energía y oxígeno.",
            "Proporcionalidad Inversa" to "Relación entre profundidad y volumen de aire.",
            "Teorema de Pitágoras 3D" to "Calcular distancias diagonales dentro del domo escolar.",
            "Trigonometría de Mareas" to "Uso de seno y coseno para predecir olas.",
            "Logaritmos de Acidez pH" to "Medir concentración de iones en agua marina.",
            "Sucesiones Geométricas" to "Crecimiento exponencial de colonias de plancton.",
            "Matrices de Corrientes" to "Organizar vectores de velocidad oceánica.",
            "Probabilidad Condicional" to "Predecir encuentros sociales y clima marino.",
            "Vectores en Fluidos" to "Sumar dirección y magnitud de corrientes cruzadas.",
            "Límites e Introducción al Cálculo" to "Analizar tasas de cambio instantáneas en olas.",
            "Estadística Inferencial" to "Desviación estándar en estudios de población coralina.",
            "Números Complejos en Ondas" to "Representar fase y amplitud de señales acústicas.",
            "Pendiente y Razón de Cambio" to "Medir inclinación de taludes submarinos.",
            "Teorema del Residuo" to "Evaluar polinomios rápidamente en pruebas escolares.",
            "Combinatoria de Especies" to "Permutaciones y combinaciones genéticas en arrecifes."
        ),
        "Química Marina" to listOf(
            "Enlace Covalente del Agua" to "Polaridad de la molécula H2O que permite disolver sales.",
            "Puentes de Hidrógeno" to "Por qué el agua tiene alto calor específico y protege la vida.",
            "Salinidad y Electrolitos" to "Iones de sodio, cloruro y magnesio en agua de mar.",
            "Equilibrio Ácido-Base pH" to "Sistema carbonato que amortigua cambios químicos del mar.",
            "Reacciones Redox" to "Transferencia de electrones en bacterias abisales.",
            "Estequiometría de Gases" to "Calcular oxígeno disuelto según temperatura del agua.",
            "Solubilidad y Saturación" to "Formación de cristales minerales en fuentes termales.",
            "Química Orgánica Marina" to "Compuestos bioactivos descubiertos en esponjas.",
            "Cinética de Catalizadores" to "Enzimas que aceleran reacciones sin gastar calor.",
            "Isótopos de Carbono" to "Datación histórica de esqueletos coralinos milenarios.",
            "Polímeros Biodegradables" to "Alternativas ecológicas hechas de celulosa de algas.",
            "Osmosis Celular" to "Regulación salina en criaturas de agua dulce y salada.",
            "Química de la Bioluminiscencia" to "Oxidación de luciferina catalizada por luciferasa.",
            "Termodinámica de Soluciones" to "Entalpía al mezclar corrientes cálidas y frías.",
            "Coloides y Espumas" to "Estructura química de las burbujas estables del spa.",
            "Electroquímica Marina" to "Celdas galvánicas de bajo impacto ambiental.",
            "Tabla Periódica Oceánica" to "Elementos traza esenciales como hierro y zinc.",
            "Espectroscopía de Absorción" to "Identificar minerales analizando colores de luz."
        ),
        "Programación Bio-Digital" to listOf(
            "Lógica Booleana y Compuertas" to "AND, OR y NOT aplicados a sensores de hábitat.",
            "Estructuras de Datos: Listas y Pilas" to "Organizar colecciones de lecciones y registros.",
            "Recursividad Fractal" to "Funciones que se llaman a sí mismas como ramas de coral.",
            "Algoritmos de Búsqueda Binaria" to "Encontrar un tema entre cientos en milisegundos.",
            "Ordenamiento Eficiente" to "Comparación entre MergeSort y QuickSort.",
            "Grafos de Corrientes" to "Hallar la ruta más corta entre escuelas marinas.",
            "Programación Orientada a Objetos" to "Modelar AquaDroids, estados y personalidades limpias.",
            "Máquinas de Estados Finitos" to "Controlar transiciones entre huevo, bebé, niño y adulto.",
            "Arquitectura Reactiva y Flujos" to "Actualizar barras de estado en tiempo real sin lag.",
            "Bases de Datos Relacionales" to "Consultas SQL seguras y migraciones sin pérdida.",
            "Criptografía de Mensajes" to "Cifrado simétrico y firmas digitales estudiantiles.",
            "Complejidad Temporal Big-O" to "Escribir código rápido que ahorra batería.",
            "Diseño de Interfaces Adaptativas" to "Layouts fluidos para cualquier tamaño de pantalla.",
            "Simulación Física con Resortes" to "Constantes elásticas y amortiguamiento para UI viva.",
            "Pruebas Automatizadas Unitarias" to "Verificar reglas de negocio antes de lanzar.",
            "Redes y Latencia Acústica" to "Protocolos resilientes ante desconexiones.",
            "Uso Saludable de Pantallas" to "Ética digital para prevenir la adicción electrónica.",
            "Inteligencia de Agentes Autónomos" to "Comportamiento de compañeros CPU en el salón."
        ),
        "Astrofísica Submarina" to listOf(
            "Gravedad Lunar y Mareas" to "Fuerzas diferenciales que deforman los océanos.",
            "Espectro Electromagnético" to "Por qué el rojo desaparece pronto y el azul penetra profundo.",
            "Océanos de Europa y Encélado" to "Lunas heladas con mares líquidos bajo su corteza.",
            "Luz Solar y Fotosfera" to "Cómo los fotones viajan 8 minutos hasta el arrecife.",
            "Agujeros Negros y Ondas" to "Analogía entre vórtices de agua y horizontes de eventos.",
            "Fusión Nuclear Estelar" to "Origen de los elementos que hoy forman perlas y cristales.",
            "Eclipses Vistos desde el Mar" to "Cambios súbitos en el comportamiento del plancton.",
            "Exoplanetas Oceánicos" to "Mundos cubiertos enteramente por agua líquida.",
            "Magnetósfera Protectora" to "Escudo invisible que desvía viento solar en los polos.",
            "Auroras Boreales y Reflejos" to "Partículas cargadas iluminando noches árticas.",
            "Relatividad del Tiempo" to "Experimentos mentales comparando relojes y cronómetros.",
            "Telescopios de Neutrinos Marinos" to "Detectores abisales que observan el cosmos desde el mar.",
            "Órbitas Elípticas de Kepler" to "Dinámica celeste y ciclos estacionales del planeta.",
            "Radiación Cósmica de Fondo" to "Eco luminoso del universo temprano.",
            "Nebulosas Planetarias" to "Inspiración cósmica de los AquaDroids tipo Cosmos.",
            "Rotación Terrestre y Efecto Coriolis" to "Por qué los giros oceánicos rotan distinto en cada hemisferio.",
            "Meteoritos y Cráteres Marinos" to "Impactos antiguos que formaron bahías circulares.",
            "Vida Extremófila Espacial" to "Similitudes entre fuentes abisales y astrobiología."
        ),
        "Literatura Oceánica" to listOf(
            "Narrativa en Primera Persona" to "Cómo transmitir inmersión desde la vista del protagonista.",
            "Poesía de las Mareas" to "Ritmo, rima y metáforas líquidas en versos libres.",
            "Crónicas de Julio Verne" to "Análisis de veinte mil leguas de aventura submarina.",
            "Mitología de Criaturas Marinas" to "Sirenas, tritones y leviatanes en culturas antiguas.",
            "Estructura del Ensayo Crítico" to "Tesis clara, argumentos sólidos y conclusión memorable.",
            "Diálogos con Personalidad" to "Reflejar emociones en el tono y vocabulario del personaje.",
            "Figuras Retóricas Avanzadas" to "Sinestesia, hipérbole y personificación del océano.",
            "Novela de Crecimiento (Bildungsroman)" to "Relatos de transición de niño a adolescente y adulto.",
            "Teatro Escolar Coral" to "Guiones colaborativos para representar en el salón.",
            "Ética en Fábulas Modernas" to "Moralejas sobre amistad, empatía y cuidado mutuo.",
            "Análisis de Cuentos Cortos" to "Economía del lenguaje y finales sorprendentes.",
            "Diarios de Exploración" to "Registro literario de viajes por fosas abisales.",
            "Tradición Oral Marina" to "Cantos y leyendas transmitidas entre generaciones.",
            "Edición y Estilo Claro" to "Eliminar redundancias y pulir cada párrafo.",
            "Sátira y Humor Inteligente" to "Crítica constructiva mediante situaciones cómicas.",
            "Reseña Cultural" to "Opinar con respeto y fundamento sobre obras de arte.",
            "Haikus del Arrecife" to "Poemas breves de 5-7-5 sílabas sobre instantes de paz.",
            "Construcción de Mundos Aero" to "Coherencia interna en ficción ecológica futurista."
        ),
        "Economía de Arrecifes" to listOf(
            "Oferta y Demanda de Perlas" to "Cómo varían los precios según la rareza de objetos.",
            "Presupuesto Personal" to "Dividir AcuaGotas entre comida, escuela y ahorro.",
            "Costo de Oportunidad" to "Elegir entre un juguete nuevo o una mascota marina.",
            "Economía Circular Sostenible" to "Reparar y reutilizar sin generar basura tóxica.",
            "Cooperativismo Escolar" to "Proyectos donde todo el salón gana colaborando.",
            "Inflación y Valor Real" to "Por qué el exceso de moneda pierde poder adquisitivo.",
            "Inversión en Educación" to "Estudiar aumenta habilidades y recompensas a largo plazo.",
            "Comercio Justo entre Bahías" to "Pagar lo justo a artesanos y cultivadores de algas.",
            "Externalidades Ambientales" to "Calcular el costo oculto de contaminar el agua.",
            "Ahorro para Emergencias" to "Reservar gotas para medicinas o reparaciones del hogar.",
            "Economía Conductual" to "Evitar compras impulsivas de gadgets adictivos.",
            "Microemprendimiento Juvenil" to "Vender artesanías de concha hechas en clase.",
            "Bienes Públicos Comunes" to "Cuidar escuelas y parques porque pertenecen a todos.",
            "Trueque vs Moneda Digital" to "Evolución histórica de los medios de intercambio.",
            "Productividad y Descanso" to "Equilibrar estudio, juego y sueño zen para rendir mejor.",
            "Finanzas Familiares" to "Planificar gastos del hogar al adoptar mascotas marinas.",
            "Riesgo y Diversificación" to "No apostar todo a una sola fuente de ingresos.",
            "Ética Empresarial Verde" to "Empresas que prosperan regenerando el océano."
        ),
        "Robótica Acuática" to listOf(
            "Sensores de Presión y Sonar" to "Cómo los drones pez miden obstáculos sin chocar.",
            "Actuadores Hidráulicos Suaves" to "Aletas robóticas flexibles seguras para peces reales.",
            "Control PID de Flotabilidad" to "Mantener profundidad exacta sin oscilar.",
            "Baterías de Estado Sólido Seguras" to "Energía sellada herméticamente contra corrosión.",
            "Visión Artificial Submarina" to "Corregir tonos azules para identificar residuos.",
            "Microcontroladores de Bajo Consumo" to "Cerebros digitales eficientes para boyas ecológicas.",
            "Propulsión Bio-Inspirada" to "Imitar el nado silencioso de mantarrayas Aero.",
            "Comunicaciones Ópticas Azules" to "Transmitir datos con láser azul a corta distancia.",
            "Materiales Anticorrosivos" to "Aleaciones y vidrios poliméricos inmunes a la sal.",
            "Mantenimiento Preventivo" to "Limpiar juntas y sensores para prolongar la vida útil.",
            "Enjambres de Limpieza" to "Robots coordinados que recolectan microplásticos.",
            "Interfaces Hápticas Táctiles" to "Motores lineales que simulan burbujas reales.",
            "Telemetría de Salud Ambiental" to "Medir oxígeno, turbidez y temperatura en vivo.",
            "Estabilidad Giroscópica" to "Evitar vuelcos durante corrientes turbulentas.",
            "Diseño Modular Reparable" to "Piezas intercambiables que evitan obsolescencia.",
            "Seguridad en Electrónica Infantil" to "Límites de tiempo y brillo saludable.",
            "Impresión 3D con Biopolímeros" to "Fabricar refugios artificiales para corales.",
            "Automatización de Acuaponía" to "Cultivos simbióticos de plantas y peces."
        ),
        "Filosofía Elemental" to listOf(
            "Empatía y Responsabilidad" to "Comprender cómo nuestras acciones afectan a quien depende de nosotros.",
            "Autonomía Adolescente" to "Equilibrar libertad personal con buenos hábitos diarios.",
            "Ética del Cuidado" to "Valorar la paciencia, la higiene y el cariño constante.",
            "Pensamiento Crítico" to "Cuestionar información antes de darla por cierta.",
            "Amistad Verdadera vs Popularidad" to "Elegir amigos que suman bienestar y respeto.",
            "Manejo de la Frustración" to "Transformar el enojo en comunicación constructiva.",
            "Atención Plena (Mindfulness)" to "Estar presente en el aquí y ahora del Modo Zen.",
            "Moderación Tecnológica" to "Disfrutar consolas y móviles sin volverse dependiente.",
            "Estética de la Naturaleza" to "Por qué los patrones vivos nos inspiran serenidad.",
            "Justicia y Equidad" to "Dar a cada integrante de la comunidad lo que necesita.",
            "Resiliencia ante Errores" to "Siempre es posible limpiar el descuido y volver a brillar.",
            "Identidad y Evolución" to "Crecer cambia nuestro cuerpo, pero conserva nuestro corazón.",
            "El Valor del Tiempo" to "Apreciar cada etapa desde el huevo hasta la madurez.",
            "Diálogo Socrático" to "Aprender haciendo preguntas profundas con curiosidad.",
            "Gratitud Cotidiana" to "Reconocer las pequeñas alegrías del hogar marino.",
            "Paciencia y Madurez" to "Construir logros duraderos paso a paso.",
            "Civismo Comunitario" to "Participar en el salón manteniendo un ambiente amable.",
            "Propósito de Vida" to "Descubrir talentos propios para ayudar al ecosistema."
        ),
        "Genética Coralina" to listOf(
            "ADN y Doble Hélice" to "Instrucciones moleculares que definen rasgos elementales.",
            "Leyes de Mendel en Peces" to "Herencia dominante y recesiva de colores escamosos.",
            "Mutaciones Benéficas" to "Variaciones raras como los matices prismáticos.",
            "Epigenética del Entorno" to "Cómo los cuidados y alimentación influyen en la salud.",
            "Diversidad Genética" to "Por qué poblaciones variadas resisten enfermedades.",
            "Células Madre Marinas" to "Base biológica de la regeneración en corales.",
            "Síntesis de Proteínas" to "Del ARN mensajero a estructuras cristalinas reales.",
            "Adaptación al Frío Polar" to "Proteínas anticongelantes en especies glaciares.",
            "Conservación de Bancos Genéticos" to "Preservar cápsulas de especies en peligro.",
            "Simbiosis Microbiana" to "Microbioma saludable que protege la piel acuática.",
            "Selección Natural Oceánica" to "Supervivencia de rasgos útiles en cada hábitat.",
            "Cromosomas y División Celular" to "Mitosis ordenada durante el crecimiento rápido.",
            "Bioética en Investigación" to "Límites morales para respetar toda forma de vida.",
            "Pigmentación Bioluminiscente" to "Genes fluorescentes estudiados bajo luz azul.",
            "Resistencia Térmica Coralina" to "Estudio para restaurar arrecifes cálidos.",
            "Filogenia de Moluscos" to "Árbol evolutivo de pulpos, caracoles y calamares.",
            "Hibridación Natural" to "Encuentro de variedades cercanas en arrecifes abiertos.",
            "Herencia Cultural vs Biológica" to "Lo que aprendemos en clase complementa lo heredado."
        ),
        "Ingeniería Aero" to listOf(
            "Cúpulas Geodésicas Submarinas" to "Triángulos de cristal que distribuyen presión por igual.",
            "Acústica Arquitectónica" to "Diseñar aulas silenciosas pese al ruido de corrientes.",
            "Materiales Compuestos Transparentes" to "Vidrio acrílico multicapa ultra resistente.",
            "Sistemas de Filtración Cerrada" to "Reciclar el 99% del agua del hogar marino.",
            "Iluminación Circadiana" to "Simular amanecer y atardecer para un sueño reparador.",
            "Ergonomía en Mobiliario" to "Sofás burbuja y escritorios cómodos para cada etapa.",
            "Climatización Geotérmica" to "Mantener temperatura agradable sin dañar corales.",
            "Seguridad Estructural Antisísmica" to "Amortiguadores líquidos para temblores del lecho.",
            "Transporte Neumático de Cápsulas" to "Tubos rápidos y silenciosos entre barrios.",
            "Purificación UV Ecológica" to "Eliminar gérmenes sin químicos agresivos.",
            "Diseño de Baños Sostenibles" to "Ahorro de agua con burbujas espumosas eficientes.",
            "Acuaponía Residencial" to "Decoración viva que purifica el aire del domo.",
            "Energía de Gradiente Salino" to "Generar electricidad aprovechando ósmosis controlada.",
            "Mantenimiento de Cristales" to "Recubrimientos hidrofóbicos que repelen suciedad.",
            "Planificación Urbana Verde" to "Equilibrar viviendas, escuelas y santuarios naturales.",
            "Prototipado Rápido" to "Probar modelos a escala antes de construir obras grandes.",
            "Aerodinámica e Hidrodinámica" to "Simulaciones de túnel de agua para cascos Aero.",
            "Accesibilidad Universal" to "Rampas fluidas y señalización clara para todas las especies."
        ),
        "Historia Universal Marina" to listOf(
            "Era de los Grandes Arrecifes" to "Expansión dorada de ecosistemas tropicales antiguos.",
            "Expediciones Oceanográficas" to "Primeros mapas completos de dorsales submarinas.",
            "Revolución Industrial Limpia" to "Transición de carbón a energías oceánicas renovables.",
            "Fundación de la Primera Secundaria" to "Acceso universal a educación avanzada para adolescentes.",
            "Derechos de las Mascotas Marinas" to "Leyes que garantizan alimento, juego e higiene.",
            "Crisis de la Basura Oceánica" to "Lección histórica que originó los baños y reciclaje.",
            "Arquitectura Frutiger 2000" to "Movimiento estético optimista centrado en naturaleza y cristal.",
            "Auge de la Tecnología Portátil" to "Cómo nacieron consolas y teléfonos sumergibles.",
            "Pacto de Convivencia Multi-Especie" to "Integración de caballitos, mantas, pulpos y AquaDroids.",
            "Renacimiento del Arte Coral" to "Explosión creativa en música, escultura y pintura.",
            "Crónica de los Exploradores Abisales" to "Descubrimiento de comunidades alrededor de fumarolas.",
            "Historia de la Medicina Acuática" to "Antídotos naturales contra hongos y suciedad.",
            "Grandes Juegos Olímpicos Marinos" to "Competencias amistosas de Eco-Rebote y Flujo Aero.",
            "Tratado de Silencio Nocturno" to "Proteger horas de descanso de ballenas y bebés.",
            "Evolución de los Calendarios" to "De ciclos lunares a cronómetros digitales precisos.",
            "Impacto de las Redes Sociales" to "Reflexión sobre amistad real vs pantallas constantes.",
            "Legado de los Guardianes Adultos" to "Cómo los egresados guían a las nuevas generaciones.",
            "Patrimonio Mundial Submarino" to "Monumentos naturales protegidos para el futuro."
        ),
        "Oratoria y Debate" to listOf(
            "Escucha Activa y Empática" to "Entender el punto de vista del compañero antes de responder.",
            "Estructura de un Discurso" to "Introducción atrapante, desarrollo claro y cierre inspirador.",
            "Lenguaje Corporal Seguro" to "Postura abierta, contacto visual amable y tono sereno.",
            "Manejo del Nerviosismo" to "Respiración burbuja profunda antes de hablar en clase.",
            "Argumentación Basada en Datos" to "Respaldar ideas con hechos reales y no rumores.",
            "Refutación Respetuosa" to "Debatir ideas sin atacar nunca a la persona.",
            "Comunicación Asertiva" to "Expresar desacuerdo con educación, nunca con groserías.",
            "Narración de Historias (Storytelling)" to "Conectar emocionalmente mediante relatos breves.",
            "Modulación de Voz y Pausas" to "Usar silencios estratégicos para dar énfasis.",
            "Trabajo en Equipo y Consenso" to "Integrar propuestas diversas en un proyecto común.",
            "Presentaciones Visuales Limpias" to "Diapositivas claras con poco texto e iconos precisos.",
            "Cómo Hacer Buenos Amigos" to "Interés genuino, amabilidad y respeto por límites.",
            "Resolución Pacífica de Conflictos" to "Mediar desacuerdos entre compañeros del salón.",
            "Entrevistas y Preguntas Abiertas" to "Descubrir intereses de otros mediante diálogo.",
            "Síntesis Rápida en 1 Minuto" to "Explicar un tema difícil con palabras sencillas.",
            "Ética en Redes y Comentarios" to "Hablar en línea con la misma cortesía que en persona.",
            "Liderazgo Colaborativo" to "Inspirar al grupo dando el ejemplo y apoyando.",
            "Discurso de Graduación" to "Celebrar el esfuerzo de pasar de niño a adulto sabio."
        )
    )

    val allTopics: List<SchoolTopic> by lazy {
        val list = mutableListOf<SchoolTopic>()
        var idx = 1
        elementaryBanks.forEach { (subject, pairs) ->
            pairs.forEach { (title, summary) ->
                list.add(
                    SchoolTopic(
                        id = "elem_$idx",
                        subject = subject,
                        title = title,
                        isSecondary = false,
                        explainSteps = listOf(
                            "📘 Materia: $subject — Tema: $title.",
                            "💡 Idea clave: $summary",
                            "🌊 Aplicación práctica: Tu AquaDroid anota cómo usar '$title' en su vida marina y comparte apuntes con la clase."
                        )
                    )
                )
                idx++
            }
        }
        var sIdx = 1
        secondaryBanks.forEach { (subject, pairs) ->
            pairs.forEach { (title, summary) ->
                list.add(
                    SchoolTopic(
                        id = "sec_$sIdx",
                        subject = subject,
                        title = title,
                        isSecondary = true,
                        explainSteps = listOf(
                            "🎓 Secundaria Abisal · $subject: $title.",
                            "🔬 Análisis profundo: $summary",
                            "✨ Síntesis estudiantil: Los alumnos adolescentes debaten aplicaciones avanzadas de '$title' en el laboratorio holográfico."
                        )
                    )
                )
                sIdx++
            }
        }
        list
    }

    val elementaryTopics: List<SchoolTopic> by lazy { allTopics.filter { !it.isSecondary } }
    val secondaryTopics: List<SchoolTopic> by lazy { allTopics.filter { it.isSecondary } }

    fun topicsForStage(stage: GrowthStage): List<SchoolTopic> = when (stage) {
        GrowthStage.TEEN, GrowthStage.ADULT -> allTopics // 330+ topics unlocked in Secundaria!
        else -> elementaryTopics // 112 elementary topics for Niño
    }

    val cpuClassmates: List<CpuClassmate> = listOf(
        // Elementary Classmates (Niño)
        CpuClassmate("cpu_perlita", "Perlita", AquaElementType.CORAL, 12f, false, "3° Primaria", "Alegre", "¡Hola! ¿Quieres estudiar Biología Marina conmigo y visitar tu casa?"),
        CpuClassmate("cpu_burbujo", "Burbujo", AquaElementType.GOTITA, -18f, false, "4° Primaria", "Curioso", "¡Tu AquaDroid es genial! ¿Podemos ser mejores amigos del salón?"),
        CpuClassmate("cpu_chispa", "Chispa", AquaElementType.TORMENTA, 22f, false, "5° Primaria", "Energético", "¡Hagamos equipo en Atrapa Burbujas y compartamos apuntes!"),
        CpuClassmate("cpu_hoja", "Verdecito", AquaElementType.SOLAR, -10f, false, "2° Primaria", "Ecológico", "Me encanta cuidar el arrecife contigo. ¿Me invitas a tu hogar?"),
        CpuClassmate("cpu_nieve", "Copito", AquaElementType.GLACIAR, 8f, false, "6° Primaria", "Tranquilo", "¿Puedo quedarme en tu hogar marino para leer juntos?"),
        CpuClassmate("cpu_nube", "Brisita", AquaElementType.AERO, 28f, false, "3° Primaria", "Soñadora", "¡Flotar contigo en clase es lo mejor! ¿Aceptas mi amistad?"),
        CpuClassmate("cpu_lucero", "Abisín", AquaElementType.ABISAL, -24f, false, "4° Primaria", "Artístico", "Dibujé tu retrato en Arte Nacáreo. ¿Somos amigos?"),

        // Secondary Classmates (Adolescente / Adulto)
        CpuClassmate("cpu_nova", "Nova", AquaElementType.COSMOS, 16f, true, "2° Secundaria", "Astrónoma", "¡Pasamos a Secundaria! ¿Estudiamos Astrofísica en tu domo?"),
        CpuClassmate("cpu_kaito", "Kaito", AquaElementType.TORMENTA, -35f, true, "1° Secundaria", "Gamer Pro", "Me gusta tu estilo en Secundaria Abisal. ¡Seamos amigos de estudio!"),
        CpuClassmate("cpu_marina", "Marina", AquaElementType.CORAL, 40f, true, "3° Secundaria", "Debatiente", "Tus ideas en Oratoria estuvieron geniales. ¿Me invitas a tu casa?"),
        CpuClassmate("cpu_glacio", "Glacio", AquaElementType.GLACIAR, -14f, true, "2° Secundaria", "Programador", "Armé un dron pez en Robótica. ¿Puedo pasar el rato en tu hogar?"),
        CpuClassmate("cpu_solaris", "Solaris", AquaElementType.SOLAR, 20f, true, "3° Secundaria", "Químico", "¡Hagamos experimentos de Bioluminiscencia en tu sala marina!"),
        CpuClassmate("cpu_zephyr", "Zephyr", AquaElementType.AERO, -28f, true, "1° Secundaria", "Skater", "¿Patinamos juntos después de clases? ¡Acepta nuestra amistad!"),
        CpuClassmate("cpu_deep", "Nautilus", AquaElementType.ABISAL, 32f, true, "2° Secundaria", "Filósofo", "Tu AquaDroid tiene gran vibra. ¿Nos hacemos compañeros de casa?")
    )

    fun classmateById(id: String?): CpuClassmate? = cpuClassmates.firstOrNull { it.id == id }

    fun classmatesForStage(stage: GrowthStage): List<CpuClassmate> =
        if (stage == GrowthStage.TEEN || stage == GrowthStage.ADULT) cpuClassmates
        else cpuClassmates.filter { !it.isSecondary }
}
