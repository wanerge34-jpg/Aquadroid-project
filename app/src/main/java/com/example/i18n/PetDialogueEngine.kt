package com.example.i18n

import com.example.data.AquaDroidEntity
import com.example.model.DroidMood
import com.example.model.DroidPersonality
import com.example.model.GrowthStage

object PetDialogueEngine {

    fun generateSpeechBubble(
        droid: AquaDroidEntity,
        lang: AppLanguage,
        cycleIndex: Int = 0
    ): String? {
        if (droid.growthStage == GrowthStage.EGG) return null
        if (droid.growthStage == GrowthStage.BABY) {
            val coos = when (lang) {
                AppLanguage.EN -> listOf("Bloop-goo! ♥", "Bubb-ba~ ✨", "Prr-bloop!")
                AppLanguage.PT -> listOf("Glub-gugu! ♥", "Bolhi-nha~ ✨", "Prr-bloop!")
                AppLanguage.FR -> listOf("Bloup-gaga! ♥", "Bulli-bou~ ✨", "Prr-bloup!")
                AppLanguage.JA -> listOf("ぷくばぶ〜 ♥", "あわわ〜 ✨", "ぷるぷく！")
                AppLanguage.ES -> listOf("¡Bloop-gugú! ♥", "¡Burbujii~ ✨", "¡Prr-blup!")
            }
            return coos[cycleIndex % coos.size]
        }

        val name = droid.name
        val personality = droid.derivedPersonality()
        val mood = droid.mood

        if (droid.isDead) {
            return when (lang) {
                AppLanguage.EN -> "💀 ... (lost to severe pollution after 20 days without care)"
                AppLanguage.PT -> "💀 ... (perdeu a vida pela poluição extrema)"
                AppLanguage.FR -> "💀 ... (emporté par la pollution après abandon)"
                AppLanguage.JA -> "💀 …（重度の汚染により力尽きました）"
                AppLanguage.ES -> "💀 ... (murió por contaminación tras días sin cuidados)"
            }
        }

        // Phase 3 (Day 5+): Severely contaminated bad evolution — super rough & rejects specific items!
        if (droid.isNeglectedBadForm || droid.neglectLevel >= 3) {
            return when (lang) {
                AppLanguage.EN -> listOf(
                    "Ugh! My body is toxic and mutated! Keep cheap snacks & toys away from me!",
                    "I can't take it anymore!! Wash this sludge in the Bathroom or give me real marine food!",
                    "Back off! Don't put gadgets or outfits on me while I'm choking in pollution!"
                )
                AppLanguage.PT -> listOf(
                    "Argh! Meu corpo está todo contaminado! Não quero brinquedos nem comida simples!",
                    "Não aguento mais essa poluição!! Me dê banho urgente e comida de verdade!",
                    "Sai pra lá! Não quero roupas nem eletrônicos enquanto estiver imundo!"
                )
                AppLanguage.FR -> listOf(
                    "Beurk ! Mon corps est tout pollué ! Garde tes jouets et algues basiques !",
                    "Je n'en peux plus !! Emmène-moi vite à la Salle de Bain avec de la vraie nourriture !",
                    "Laisse-moi ! Pas de gadgets tant que je suis contaminé !"
                )
                AppLanguage.JA -> listOf(
                    "うぅっ…体が汚染でドロドロだ！おもちゃも安物のごはんもいらない！",
                    "もう限界だよ…バスルームで洗って高級なエサをくれないとダメ！",
                    "触るなっ！汚れがひどすぎて服もゲームも無理！"
                )
                AppLanguage.ES -> listOf(
                    "¡Puaj! ¡Mi cuerpo está contaminado y no puedo más! ¡No quiero algas simples ni juguetes!",
                    "¡Quítame tus pantallas y ropa! ¡Llévame al Baño y dame comida marina buena O EMPEORARÉ!",
                    "¡Hmph! ¡Estoy demasiado rudo y tóxico para tus caprichos! ¡Límpia la casa y báñame!"
                )
            }.let { it[cycleIndex % it.size] }
        }

        // Phase 2 (Day 1 to Day 5): Rebellious, rude & dirty skin
        if (droid.neglectLevel == 2 || mood == DroidMood.GROSERO) {
            return when (lang) {
                AppLanguage.EN -> listOf(
                    "Oh NOW you show up? Look at my dirty skin, it's your fault!",
                    "Hmph! Leave me alone! I'm done waiting nicely—clean this house!",
                    "Don't tell me what to do! Scrub my skin in the Bathroom first!"
                )
                AppLanguage.PT -> listOf(
                    "Só agora você aparece? Minha pele está toda suja por sua culpa!",
                    "Hmph! Não me dá ordens! Limpa essa casa logo!",
                    "Tô revoltado! Me dá um banho no Banheiro agora!"
                )
                AppLanguage.FR -> listOf(
                    "C'est maintenant que tu arrives ? Ma peau est toute sale par ta faute !",
                    "Hmph ! Laisse-moi tranquille et nettoie cette maison !",
                    "Je fais ma crise ! Direction la Salle de Bain tout de suite !"
                )
                AppLanguage.JA -> listOf(
                    "今ごろ来ても遅いよ！肌が汚れちゃったじゃないか！",
                    "ふんっ！もう言うこと聞かないもん！早く掃除してお風呂に入れて！",
                    "放っておいたくせに、ベタベタ触らないでよ！"
                )
                AppLanguage.ES -> listOf(
                    "¿Hasta ahora apareces? ¡Mira qué sucia tengo la piel por tu culpa!",
                    "¡Hmph, déjame en paz! ¡No te pienso hacer caso hasta que limpies la casa y me bañes!",
                    "¡Qué grosería dejarme abandonado más de un día! ¡Limpia el piso y dame de comer!"
                )
            }.let { it[cycleIndex % it.size] }
        }

        // Phase 1 (4 hours+): Bored face + accidental poop on floor
        if (droid.neglectLevel == 1 || droid.poopCount > 0 || mood == DroidMood.ABURRIDO) {
            return when (lang) {
                AppLanguage.EN -> listOf(
                    "*Yawn*... I've been bored for hours! Oops, I had an accident on the floor... tap to clean it!",
                    "Sooo bored... clean up the mess on the floor and play with me!",
                    "Hours with nothing to do... don't forget to tap the poop to clean the floor!"
                )
                AppLanguage.PT -> listOf(
                    "*Bocejo*... Que tédio! Ops, fiz cocô na casa sem querer... toque para limpar!",
                    "Horas entediado... limpa a sujeira do chão e brinca comigo!",
                    "Tô morrendo de tédio aqui sozinho..."
                )
                AppLanguage.FR -> listOf(
                    "*Bâillement*... Quel ennui depuis des heures ! Oups, j'ai fait caca... touche pour nettoyer !",
                    "Je m'ennuie trop... nettoie le sol et joue avec moi !",
                    "Pfff, des heures sans rien faire..."
                )
                AppLanguage.JA -> listOf(
                    "ふあぁ…何時間も退屈だよ…あ、ついお家でウンチしちゃった…タップして片付けて！",
                    "退屈すぎて動きたくない…床を掃除して遊ぼうよ！",
                    "ほったらかしは退屈だよ〜"
                )
                AppLanguage.ES -> listOf(
                    "*Bostezo*... Qué aburrimiento llevo horas aquí... ups, hice caca por accidente, ¡tócala para limpiar!",
                    "Me aburro muchísimo... limpia la caca del piso y juega conmigo antes de que me enoje.",
                    "Llevo horas aburrido en casa... ¿hacemos algo divertido?"
                )
            }.let { it[cycleIndex % it.size] }
        }

        if (mood == DroidMood.ENOJADO) {
            return when (lang) {
                AppLanguage.EN -> "I'm really grumpy! Nobody feeds or washes me on time!"
                AppLanguage.PT -> "Estou muito bravo! Quero comida e atenção!"
                AppLanguage.FR -> "Je suis fâché ! Occupe-toi mieux de moi !"
                AppLanguage.JA -> "ぷんぷん！お世話をサボらないでよ！"
                AppLanguage.ES -> "¡Estoy súper enojado! ¿Es que ya no me quieres cuidar?"
            }
        }

        if (mood == DroidMood.ADICTO) {
            return when (lang) {
                AppLanguage.EN -> "Just... one more level on my screen... don't take it away!"
                AppLanguage.PT -> "Só mais uma fase na tela... não tira meu eletrônico!"
                AppLanguage.FR -> "Encore un niveau sur mon écran... ne le coupe pas !"
                AppLanguage.JA -> "あと1ステージだけ…ゲーム機取り上げないで！"
                AppLanguage.ES -> "Solo un nivel más... ¡mi pantalla brilla tanto! No me la quites..."
            }
        }

        if (mood == DroidMood.TRISTE) {
            return when (lang) {
                AppLanguage.EN -> "Sniff... I feel lonely and messy today..."
                AppLanguage.PT -> "Sniff... estou me sentindo tristinho hoje..."
                AppLanguage.FR -> "Sniff... je me sens triste et seul aujourd'hui..."
                AppLanguage.JA -> "しくしく…なんだか今日はさみしいな…"
                AppLanguage.ES -> "Sniff... me siento muy triste y descuidado hoy..."
            }
        }

        if (droid.isSleeping) {
            return when (lang) {
                AppLanguage.EN -> "Zzz... dreaming of crystal reefs..."
                AppLanguage.PT -> "Zzz... sonhando com recifes de cristal..."
                AppLanguage.FR -> "Zzz... je rêve de récifs de cristal..."
                AppLanguage.JA -> "Zzz... クリスタルの夢…"
                AppLanguage.ES -> "Zzz... soñando con burbujas suaves..."
            }
        }

        // Scripted personality dialogue for CHILD, TEEN, ADULT!
        val lines = when (lang) {
            AppLanguage.EN -> when (personality) {
                DroidPersonality.ESTUDIOSO -> listOf(
                    "I took great notes at school today! Want to check the blackboard?",
                    "Grade ${droid.schoolGrade} is awesome—ocean science is super fun!",
                    "Wait till I show my classmates our ${droid.elementType.localizedName(lang)} aura!"
                )
                DroidPersonality.TECH_ADICTO -> listOf(
                    "Whoa, that gadget is tempting... maybe we should play outside instead?",
                    "My eyes feel square from screens, let's do an AquaGame!"
                )
                DroidPersonality.REBELDE -> listOf(
                    "Ugh, being a Teen means school gets serious, right?",
                    "I'm totally fine! Maybe just don't hover over me, haha.",
                    "Let's customize the Marine Home—it needs cooler vibes!"
                )
                DroidPersonality.JUGUETON -> listOf(
                    "Yay $name is bouncing! Wanna play a mini-game or invite a friend?",
                    "Boing boing! This toy is my favorite treasure!"
                )
                DroidPersonality.GRUNON -> listOf(
                    "Keep the water sparkling or I'll sulk again!",
                    "Hmph... okay, maybe your pets are kinda cute."
                )
                DroidPersonality.DULCE -> listOf(
                    "Thanks for taking such sweet care of me! ♥",
                    "Our underwater house feels so cozy and bright!",
                    "I love being your ${droid.growthStage.localizedName(lang)} partner!"
                )
            }
            AppLanguage.PT -> when (personality) {
                DroidPersonality.ESTUDIOSO -> listOf(
                    "Anotei tudo na aula hoje! Vamos revisar o quadro?",
                    "Estou na série ${droid.schoolGrade}! Aprender é incrível!"
                )
                DroidPersonality.TECH_ADICTO -> listOf("Esses eletrônicos viciam muito... vamos dar uma pausa!")
                DroidPersonality.REBELDE -> listOf("Ser adolescente no Secundário dá trabalho, mas eu curto!")
                DroidPersonality.JUGUETON -> listOf("Eba! Vamos brincar juntos na nossa casa marinha!")
                DroidPersonality.GRUNON -> listOf("Mantenha tudo limpo ou fico emburrado de novo!")
                DroidPersonality.DULCE -> listOf(
                    "Obrigado por cuidar de mim com tanto carinho! ♥",
                    "Nossa casa submarina está linda!"
                )
            }
            AppLanguage.FR -> when (personality) {
                DroidPersonality.ESTUDIOSO -> listOf("J'ai pris plein de notes en classe ! Niveau scolaire ${droid.schoolGrade} !")
                DroidPersonality.TECH_ADICTO -> listOf("Attention aux écrans, jouons plutôt dans la vraie eau !")
                DroidPersonality.REBELDE -> listOf("L'adolescence au collège marin, c'est tout un style !")
                DroidPersonality.JUGUETON -> listOf("Youpi ! On joue ou on invite des amis du cours ?")
                DroidPersonality.GRUNON -> listOf("Garde cette maison propre ou je boude !")
                DroidPersonality.DULCE -> listOf("Merci de si bien t'occuper de moi ! ♥")
            }
            AppLanguage.JA -> when (personality) {
                DroidPersonality.ESTUDIOSO -> listOf("今日も学校でしっかりノートを取ったよ！学年${droid.schoolGrade}！")
                DroidPersonality.TECH_ADICTO -> listOf("画面の見過ぎに注意だね…たまにはお風呂でリフレッシュしよう！")
                DroidPersonality.REBELDE -> listOf("ティーン期はちょっぴりクールに行きたい気分なんだ。")
                DroidPersonality.JUGUETON -> listOf("わーい！おもちゃかミニゲームで遊ぼうよ！")
                DroidPersonality.GRUNON -> listOf("ちゃんとお世話してくれないとまた怒るからね！")
                DroidPersonality.DULCE -> listOf("いつも優しくお世話してくれてありがとう！♥")
            }
            AppLanguage.ES -> when (personality) {
                DroidPersonality.ESTUDIOSO -> listOf(
                    "¡Hoy apunté cosas geniales en clase! Ya voy en grado ${droid.schoolGrade}.",
                    "Me encanta estudiar en la escuela marina y hacer nuevos amigos CPU.",
                    if (droid.growthStage.ordinal >= GrowthStage.TEEN.ordinal) {
                        "¡La Secundaria tiene más de 300 temas fascinantes!"
                    } else {
                        "Cuando crezca a Adolescente pasaré a Secundaria Abisal."
                    }
                )
                DroidPersonality.TECH_ADICTO -> listOf(
                    "Mmm... extraño mi consola, ¿me la dejas otro ratito?",
                    "¡Ojo! En adolescencia me vuelvo adicto rapidísimo si no me quitas la pantalla."
                )
                DroidPersonality.REBELDE -> listOf(
                    "¿Qué onda? Ser adolescente es intenso, necesito estilo y espacio.",
                    "A veces me pongo rebelde si se me junta la escuela con las ganas de jugar.",
                    "Decorar la casa marina con otro tema quedaría épico."
                )
                DroidPersonality.JUGUETON -> listOf(
                    "¡Wiii! ¡Me encanta rebotar libre por toda la casa marina!",
                    "¿Jugamos con mi juguete favorito o vamos a AcuaJuegos?"
                )
                DroidPersonality.GRUNON -> listOf(
                    "Más te vale mantener la casa limpia y mi plato lleno...",
                    "Bueno, ya casi se me pasa el enojo si me das unos mimos."
                )
                DroidPersonality.DULCE -> listOf(
                    "¡Gracias por cuidarme tan bonito! Nuestro hogar marino brilla ♥",
                    "¡Eres la mejor compañía! Me siento súper cuidado y feliz.",
                    if (droid.friendIds().isNotEmpty()) {
                        "¡Qué feliz estoy de que nuestros amigos de la escuela vivan aquí!"
                    } else {
                        "Si voy a la escuela quizá haga un amigo nuevo para traer a casa."
                    }
                )
            }
        }
        return lines[cycleIndex % lines.size]
    }
}
