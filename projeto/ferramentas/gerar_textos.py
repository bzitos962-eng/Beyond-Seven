"""Todos os textos do jogo, em portugues e ingles. Uso: python ferramentas/gerar_textos.py  (tambem confere se o codigo usa alguma chave que nao existe)"""
import json, pathlib, re
R = pathlib.Path(__file__).resolve().parent.parent
T = {}   # chave: (pt, en)
def g(pre, **k):
    for c, v in k.items(): T[f"{pre}.{c}"] = v

F = "fala.setealem"; M, V, MO, LI = ("Mãe|", "Mom|"), ("Voz|", "Voice|"), ("Motorista|", "Driver|"), ("Lia|", "Lia|")
def q(quem, pt, en): return quem[0] + pt, quem[1] + en
g(F,
  briga1=q(M, "Você não vai sair a essa hora.", "You're not going out at this hour."),
  briga2=("Vou sim. Cansei dessa casa.", "Yes, I am. I'm sick of this house."),
  briga3=q(M, "Então vai! Vai e vê se eu ligo!", "Then go! Go, see if I care!"),
  briga4=("Ótimo. Não me espera acordada.", "Great. Don't wait up."),
  briga5=q(M, "...Espera. Espera, volta aqui.", "...Wait. Wait, come back here."),
  rua1=("Que se dane. Pego qualquer ônibus e vou pra longe.", "Whatever. I'll take any bus and go far away."),
  parada0=("Sete Além? Isso não tava escrito quando eu subi.", "Sete Além? That wasn't written there when I got on."),
  lago_volta=("Tô no deque de novo. E a chave voltou pro lugar dela.", "I'm back on the dock. And the key is where it was."),
  rua2=("O ponto fica no fim da rua.", "The stop is at the end of the street."),
  ponto1=("Será que ainda passa algum? Deixa eu ver o horário.", "Is there even one left tonight? Let me check the timetable."),
  ponto3=("Olha lá, tá vindo um.", "Oh, there's one coming."),
  ponto4=("Nem tem nome. Tanto faz, eu quero é ir embora.", "It has no name on it. Whatever, I just want to leave."),
  viagem1=("Aqui no fundo tá bom. Ninguém me enche.", "The back is fine. Nobody bothers me here."),
  viagem2=("O motorista nem me deu boa noite.", "The driver didn't even say good evening."),
  viagem3=("Depois eu respondo ela.", "I'll answer her later."),
  viagem4=("Ué. Todo mundo dormiu ao mesmo tempo?", "Huh. Did everybody fall asleep at once?"),
  viagem5=("Eu não conheço essa estrada. Deixa eu ver o mapa no celular.", "I don't know this road. Let me check the map on my phone."),
  viagem6=("Não aparece nada. Nem a rua, nem onde eu tô.", "There's nothing. No road, not even where I am."),
  viagem7=("Rádio|...com sete passageiros a bordo... repito... o veículo não chegou...", "Radio|...seven passengers aboard... I repeat... the vehicle never arrived..."),
  viagem8=("Por que todo mundo virou pra mim?", "Why did everybody turn to look at me?"),
  viagem9=("Cadê todo mundo?", "Where did everybody go?"),
  viagem10=("Moço? Para aqui, por favor. Moço!", "Sir? Stop here, please. Sir!"),
  fimdalinha=q(MO, "Fim da linha. Todos precisam descer.", "End of the line. Everyone must get off."),
  parada1=("Ei! Ei, espera!", "Hey! Hey, wait!"),
  parada2=("Ele sumiu no meio da estrada. Tem que ter outro ônibus de volta.", "It vanished in the middle of the road. There has to be a bus back."),
  horario1=("Todos às 23:47. Que horas são agora?", "All of them at 23:47. What time is it now?"),
  horario2=("23:47. Tá, isso não tem graça. E tá escuro demais, preciso de uma luz.", "23:47. Okay, not funny. And it's way too dark, I need a light."),
  lanterna=("Uma lanterna no lixo. E funciona!", "A flashlight in the trash. And it works!"),
  orelhao1=("Um orelhão tocando? Aqui?", "A pay phone ringing? Out here?"),
  tel1=("Alô?", "Hello?"),
  tel2=q(V, "...", "..."),
  tel3=("Alô! Eu tô numa parada, não sei onde. Me ajuda?", "Hello! I'm at some bus stop, I don't know where. Can you help me?"),
  tel4=q(V, "Você desceu do ônibus?", "Did you get off the bus?"),
  tel5=("Desci. Que lugar é esse?", "I did. What is this place?"),
  tel6=q(V, "Ele só volta quando falta alguém. Não fica parado na luz.", "It only comes back when someone is missing. Don't stand in the light."),
  tel7=("Desligou. ...Tem alguém lá no portão?", "They hung up. ...Is someone over by the gate?"),
  vulto1=("Aquilo não era uma pessoa. Era alto demais.", "That wasn't a person. It was too tall."),
  vulto2=("Eu tenho que sair daqui. O portão tá com corrente, mas naquele barraco deve ter alguma ferramenta.", "I have to get out of here. The gate is chained, but that shack must have some tool."),
  alicate=("Um alicate. Isso corta a corrente.", "Bolt cutters. That'll do for the chain."),
  portao1=("Tem placa de vila pra lá. Alguém vai me deixar usar o telefone.", "There's a sign for a village. Someone will let me use a phone."),
  vila1=("Oi? Tem alguém em casa?", "Hello? Anybody home?"),
  vila2=("As luzes tão acesas, mas não tem ninguém. Vou olhar as casas abertas.", "The lights are on, but nobody's here. I'll check the open houses."),
  doc_jornal=("1987... sete passageiros. O rádio do ônibus falou em sete.", "1987... seven passengers. The bus radio said seven."),
  doc_bilhete=("Quem escreveu isso morava aqui? Onde foi parar?", "Whoever wrote this lived here? Where did they go?"),
  doc_foto=("Essa foto é daqui, desta casa.", "This photo was taken here, in this house."),
  parede1=("O celular vê o que a gente não vê? Tá bom, né.", "The phone sees what we can't? Yeah, right."),
  parede2=("Bom... a foto era dessa casa verde, dessa parede do fundo. Vou olhar com a câmera.", "Well... the photo was of the green house, that back wall. I'll look through the camera."),
  pier1=("Eu não tinha visto isso. Uma chave no fim do píer... ok.", "That wasn't there before. A key at the end of the pier... okay."),
  correr=("Sai! SAI!", "Get away! GET AWAY!"),
  chave1=("Ele parou. Não sai de perto da água.", "It stopped. It won't leave the water."),
  chave2=("A chave tem uma etiqueta: POSTO. Passei por um posto na estrada.", "The key has a tag: GAS STATION. I passed one on the road."),
  sumiu=("Ele tava atrás de mim. Ele tava bem atrás de mim.", "He was behind me. He was right behind me."),
  posto1=("Sem energia. Mas olha ali, um rádio de caminhoneiro.", "No power. But look, a trucker's radio."),
  posto2=("Se eu ligar o gerador, dá pra chamar alguém. Preciso de combustível.", "If I start the generator, I can call someone. I need fuel."),
  galao=("Vazio. Dá pra encher na bomba, lá fora.", "Empty. I can fill it at the pump outside."),
  bomba=("Saiu um restinho. O gerador fica atrás da loja.", "There was a little left. The generator is behind the shop."),
  luz1=("Funcionou! Luz!", "It worked! Lights!"),
  luz2=("Agora o rádio.", "Now the radio."),
  vidro1=("Não. Não, não. Tem alguém no vidro.", "No. No, no. Someone's at the glass."),
  vidro2=("Calma. Calma. Foi embora.", "Easy. Easy. It's gone."),
  vidro3=("A moça do rádio falou de um hospital no centro. Vou pela estrada, pro norte.", "The woman on the radio said something about a hospital downtown. Up the road, north."),
  cidade1=("Uma cidade inteira. Largaram até os carros.", "A whole city. They even left the cars behind."),
  praca1=("As luzes tão apagando atrás de mim. Não vou parar.", "The lights are going out behind me. I'm not stopping."),
  praca2=("O hospital fica pra direita. Tá aceso.", "The hospital is to the right. Its lights are on."),
  hospital1=("Oi? ...Eles não se mexem. Eu só preciso achar os registros.", "Hello? ...They don't move. I just need to find the records."),
  doc_ficha1=("Desceu do ônibus. Que nem eu.", "Got off the bus. Just like me."),
  doc_ficha2=("Ele também brigou em casa antes de sair.", "He had a fight at home before leaving too."),
  doc_ficha3=("Todo mundo aqui chegou às 23:47.", "Everyone here arrived at 23:47."),
  fichas1=("Todos brigaram com alguém e saíram de casa. Todos.", "They all had a fight and left home. Every one of them."),
  fichas2=("Falta a gaveta do arquivo, no andar de cima. A última sala.", "There's still the file cabinet, upstairs. The last room."),
  hoje1=("Essa ficha é de hoje. Essa ficha é minha.", "This file is from today. This file is mine."),
  hoje2=("Tem uma chave presa nela. Estação. Eu vou embora daqui agora.", "There's a key clipped to it. Station. I'm leaving right now."),
  correr2=("Aquilo não tinha rosto.", "It had no face."),
  estacao1=("Não tem trem. Claro que não tem trem. Mas alguém deixou alguma coisa no balcão.", "No train. Of course there's no train. But someone left something on the counter."),
  floresta1=("Seguir as fitas vermelhas. Onde não tiver fita, usar a câmera. E ele só anda quando eu não olho.", "Follow the red ribbons. Where there are none, use the camera. And it only moves when I'm not looking."),
  fugir=("CORRE!", "RUN!"),
  tunel1=("Tá lá em cima. Dá pra ouvir ele raspando a tampa. Eu só posso ir pra frente.", "It's up there. I can hear it scratching the hatch. I can only go forward."),
  garagem1=("Uma garagem de ônibus... no fim de um túnel?", "A bus garage... at the end of a tunnel?"),
  garagem2=("É ele. É o mesmo ônibus. Só que tá podre.", "That's it. That's the same bus. Only it's rotten."),
  doc_registro=("Sete passageiros, além do motorista. Sete... além. É daí que vem o nome.", "Seven passengers, beyond the driver. Seven... beyond. That's where the name comes from."),
  doc_carta=("Ela nunca chegou a entregar.", "She never got to give it to him."),
  fita1=("Motorista|Aqui é o Anselmo, da linha sete. Se alguém achar essa fita...", "Driver|This is Anselmo, line seven. If anyone finds this tape..."),
  fita2=q(MO, "A Lia brigou comigo e fugiu de casa. Eu só fui ver quem ela era pelo espelho, com o ônibus já andando.", "Lia fought with me and ran away. I only saw it was her in the mirror, once we were already moving."),
  fita3=q(MO, "Eu olhei pra trás. Foi um segundo. Só um segundo.", "I looked back. It was one second. Just one second."),
  fita4=q(MO, "Quando voltei a olhar pra frente, não tinha mais estrada. Tinha água.", "When I looked ahead again, there was no road. There was water."),
  fita5=q(MO, "Desde então eu faço a linha toda noite. Falta alguém no lugar dela. Sempre falta alguém.", "Since then I drive the line every night. Someone is missing from her seat. Someone is always missing."),
  porta1=("Então ele pega quem saiu de casa brigado.", "So he picks up people who left home angry."),
  porta2=("Aquela porta não tava ali. ...Essa é a porta da minha casa.", "That door wasn't there. ...That's the door of my house."),
  casa1=("Mãe?", "Mom?"),
  casa2=("Tá tudo igual. Mas não é aqui. As fotos não têm rosto.", "Everything's the same. But this isn't it. The photos have no faces."),
  retrato1=("Tem alguém na sala.", "Someone's in the living room."),
  mae1=("Mãe? Mãe, é você?", "Mom? Mom, is that you?"),
  mae2=q(M, "Graças a Deus. Onde você tá? Eu fui no ponto, não tinha ninguém.", "Thank God. Where are you? I went to the stop, there was nobody."),
  mae3=("Desculpa. Eu não devia ter saído daquele jeito.", "I'm sorry. I shouldn't have left like that."),
  mae4=q(M, "Eu também falei o que não devia. Só volta. A porta tá aberta.", "I said things I shouldn't have too. Just come back. The door's open."),
  mae5=("Eu vou voltar. Eu prometo.", "I'm coming back. I promise."),
  mae6=q(M, "Vem andando. E não olha pra trás, tá? Vem.", "Just walk. And don't look back, okay? Come."),
  sair1=("23:48. O relógio andou.", "23:48. The clock moved."),
  volta1=("A parada. O ônibus voltou.", "The bus stop. The bus is back."),
  volta2=("Tem um lugar vazio. Ele tá guardando pra mim.", "There's an empty seat. He's saving it for me."),
  volta3=("Eu posso subir... ou ir a pé pela estrada, pro lado de onde a gente veio.", "I can get on... or walk down the road, back the way we came."),
  volta4=("Eu tenho a carta da Lia, e o retrato dos sete. Ele precisa ver isso.", "I have Lia's letter, and pictures of all seven. He needs to see this."),
  andar1=("Reto até em casa. E eu não vou olhar pra trás.", "Straight home. And I won't look back."),
  atras1=("Passageiro|Ei. Você esqueceu a sua mochila.", "Passenger|Hey. You forgot your backpack."),
  atras2=("Mãe?|Espera! Eu tô aqui atrás! Olha pra mim!", "Mom?|Wait! I'm right behind you! Look at me!"),
  atras3=("Não é ela. Não é ela. Ela pediu pra eu não olhar.", "It's not her. It's not her. She told me not to look."),
  atras4=("Mãe?|Eu nunca te amei.", "Mom?|I never loved you."),
  olhou=("Eu olhei. Não posso olhar.", "I looked. I can't look."),
  chegou=("É a minha rua. É a minha rua mesmo!", "That's my street. That's really my street!"),
  abraco1=q(M, "Você voltou. Você voltou!", "You're back. You're back!"),
  abraco2=("Mãe!", "Mom!"),
  abraco3=q(M, "Você tá gelando. Vem cá, me abraça direito.", "You're freezing. Come here, hug me properly."),
  abraco4=("Eu achei que nunca mais ia te ver.", "I thought I'd never see you again."),
  abraco5=q(M, "Eu fiquei a noite toda nessa porta. Não ia sair daqui sem você.", "I stood at this door all night. I wasn't leaving without you."),
  abraco6=("Eu falei que cansei dessa casa. Era mentira.", "I said I was sick of this house. It was a lie."),
  abraco7=q(M, "E eu falei que não ligava. Eu ligo. Eu ligo muito.", "And I said I didn't care. I do. I care so much."),
  abraco_lia1=("Um pai me pediu pra nunca mais brigar com você.", "A father asked me to never fight with you again."),
  abraco_lia2=q(M, "Que pai?", "Whose father?"),
  abraco_lia3=("Depois eu te conto tudo.", "I'll tell you everything later."),
  abraco8=("Eu te amo, mãe.", "I love you, Mom."),
  abraco9=q(M, "Eu também te amo. Agora vem, que eu vou passar um café.", "I love you too. Now come on, I'll make us some coffee."),
  novo1=("Eu só quero sentar um pouco.", "I just want to sit down for a while."),
  novo2=q(MO, "Lotado.", "Full."),
  novo3=("Moço, esse ônibus vai pra onde?", "Sir, where does this bus go?"),
  novo4=q(MO, "Buscar o próximo.", "To pick up the next one."),
  verdade1=("Moço. Seu Anselmo. Isso aqui é seu.", "Sir. Anselmo. This is yours."),
  verdade2=q(MO, "...Essa letra é dela.", "...That's her handwriting."),
  verdade3=("Ela não fugiu de você. Ela pegou o seu ônibus de propósito, pra pedir desculpa.", "She wasn't running away from you. She took your bus on purpose, to say sorry."),
  verdade4=q(MO, "Trinta e tantos anos procurando alguém pro lugar dela.", "Thirty-odd years looking for someone to fill her seat."),
  verdade5=q(MO, "Sobe. Essa é a última viagem. Eu te levo em casa.", "Get on. This is the last ride. I'll take you home."),
  verdade6=q(LI, "Pai? A gente já tá chegando?", "Dad? Are we almost there?"),
  verdade7=q(MO, "Já, filha. Já tá chegando.", "Almost, sweetheart. Almost there."),
  verdade8=q(MO, "Obrigado. Desce na sua rua e não briga mais com a sua mãe, não.", "Thank you. Get off at your street, and don't fight with your mother anymore."),
  verdade9=("Pode deixar.", "I won't."),
  trancada=("Trancada.", "Locked."),
  pilha=("Pilhas. Boa.", "Batteries. Nice."),
  pilha_fraca=("A lanterna tá ficando fraca. Preciso de pilha.", "The flashlight's getting weak. I need batteries."),
  longe=("Não. Por aí não. Eu vou pro ponto.", "No. Not that way. I'm going to the stop."),
  mata1=("Eu entrei no mato e... saí aqui de novo?", "I walked into the woods and... came out here again?"),
  mata2=("Não adianta. A mata me traz de volta.", "It's no use. The woods bring me back."),
  foto_1=("Tinha alguém ali! Só dá pra ver pela câmera. O celular chiou quando eu cheguei perto.", "There was someone there! I can only see them through the camera. The phone hissed when I got close."),
  foto_2=("Mais um. Eles não fazem nada. Só ficam ali.", "Another one. They don't do anything. They just stand there."),
  foto_3=("Três. As roupas são antigas.", "Three. Their clothes are old."),
  foto_4=("Quatro. Será que são os do jornal?", "Four. Are these the ones from the newspaper?"),
  foto_5=("Cinco. Faltam dois.", "Five. Two to go."),
  foto_6=("Seis. Falta um.", "Six. One left."),
  fotos_todas=("Sete. Os sete passageiros. Alguém devia lembrar deles.", "Seven. All seven passengers. Someone should remember them."))

g("objetivo.setealem", rua=("Vá até o ponto de ônibus, no fim da rua", "Go to the bus stop at the end of the street"), esperar=("Veja o horário do ônibus", "Check the bus timetable"), embarcar=("Entre no ônibus", "Get on the bus"), viagem=("Abra o celular (E) e olhe o mapa", "Open your phone (E) and look at the map"), descer=("Desça do ônibus", "Get off the bus"),
  horario=("Veja o horário da volta", "Check the timetable for a way back"), pilhas=("Procure uma luz na lixeira", "Look for a light in the trash bin"), telefone=("Atenda o orelhão", "Answer the pay phone"), alicate=("Procure uma ferramenta no barraco", "Look for a tool in the shack"), portao=("Corte a corrente do portão", "Cut the chain on the gate"),
  vila=("Siga a estrada até a vila, à esquerda", "Follow the road to the village, on the left"), casas=("Procure alguém nas casas abertas", "Look for someone in the open houses"), parede=("Olhe a parede da casa verde pela câmera (R)", "Look at the green house's back wall through the camera (R)"), pier=("Pegue a chave no fim do píer", "Get the key at the end of the pier"), correr=("CORRA PARA LONGE DA ÁGUA", "RUN AWAY FROM THE WATER"),
  posto=("Abra o posto, na estrada", "Unlock the gas station on the road"), galao=("Procure combustível", "Look for fuel"), bomba=("Encha o galão na bomba", "Fill the can at the pump"), gerador=("Ligue o gerador, atrás da loja", "Start the generator behind the shop"), radio=("Chame alguém pelo rádio", "Call someone on the radio"), vidro=("Vá para a cidade, ao norte", "Go to the city, north"),
  cidade=("Ande até o centro", "Walk downtown"), hospital=("Entre no hospital", "Enter the hospital"), fichas=("Procure os registros de quem chegou", "Find the records of those who arrived"), arquivo=("Abra o arquivo da última sala, no andar de cima", "Open the cabinet in the last room upstairs"), estacao=("Saia do hospital e vá para a estação", "Leave the hospital and get to the station"),
  mapa=("Veja o que deixaram no balcão", "See what was left on the counter"), floresta=("Atravesse a floresta. Siga as fitas", "Cross the forest. Follow the ribbons"), fugir=("CORRA ATÉ O ALÇAPÃO", "RUN TO THE HATCH"), tunel=("Siga pelo túnel", "Follow the tunnel"), garagem=("Descubra o que aconteceu com o ônibus", "Find out what happened to the bus"), porta=("Abra a porta da sua casa", "Open the door to your home"), casa=("Procure sua mãe", "Look for your mother"), atender=("Atenda o celular (E)", "Answer your phone (E)"), sair=("Saia pela porta da frente", "Leave through the front door"),
  onibus=("Fale com o motorista, ou volte a pé pela estrada", "Talk to the driver, or walk back down the road"), andar=("Volte para casa", "Go home"))
g("capitulo.setealem", **{"0": ("O Último Ônibus", "The Last Bus"), "1": ("A Última Parada", "The Last Stop"), "2": ("Uma Vila Vazia", "An Empty Village"), "3": ("Sinais de Vida", "Signs of Life"), "4": ("O Hospital", "The Hospital"), "5": ("A Floresta", "The Forest"), "6": ("A Origem", "The Origin"), "7": ("A Volta", "The Way Back"),
  "0.numero": ("Prólogo", "Prologue"), **{f"{i}.numero": (f"Capítulo {i}", f"Chapter {i}") for i in range(1, 8)}})
g("faz.setealem", ler=("Ler", "Read"), revirar=("Procurar", "Search"), atender=("Atender", "Answer"), pegar=("Pegar", "Take"), cortar=("Cortar a corrente", "Cut the chain"), destrancar=("Destrancar", "Unlock"), encher=("Encher o galão", "Fill the can"), abastecer=("Abastecer e ligar", "Fuel up and start"), radio=("Usar o rádio", "Use the radio"), abrir=("Abrir", "Open"), entrar=("Entrar", "Get in"), ouvir=("Ouvir a fita", "Play the tape"), sair=("Sair", "Leave"), embarcar=("Entrar no ônibus", "Get on the bus"), falar=("Falar com o motorista", "Talk to the driver"), descer=("Descer", "Get off"))
g("msg.setealem", **{"1": q(M, "Você saiu mesmo? A essa hora?", "Did you really leave? At this hour?"), "2": q(M, "Volta, por favor. Eu não quis dizer aquilo.", "Please come back. I didn't mean it."), "3": q(M, "Já chegou? Me avisa quando chegar.", "Did you get there? Let me know when you do."), "4": ("Número desconhecido|quem tá do seu lado?", "Unknown number|who is that next to you?"), "5": q(M, "Tá tudo bem? Seu celular diz que você tá no fundo da represa.", "Are you okay? Your phone says you're at the bottom of the reservoir."), "6": ("Número desconhecido|tem um lugar vazio do meu lado", "Unknown number|there's an empty seat next to me"), "7": q(M, "Eu tô na porta te esperando.", "I'm at the door waiting for you.")})
g("doc.setealem",
  horario0=("Ponto 14 - Horários|Linha 03 Centro . . . . 22:10|Linha 11 Rodoviária . . 22:40|Linha 05 Hospital . . . 23:05|Escrito à mão, embaixo de tudo:|Último . . . . . . . . . . . 23:47", "Stop 14 - Timetable|Line 03 Downtown . . . . 22:10|Line 11 Bus Terminal . . 22:40|Line 05 Hospital . . . . 23:05|Handwritten, below everything else:|Last one . . . . . . . . . 23:47"),
  horario=("Viação Sete Além|Chegadas:|23:47   23:47   23:47|23:47   23:47   23:47|Partidas:|Quando houver lugar.", "Sete Além Bus Company|Arrivals:|23:47   23:47   23:47|23:47   23:47   23:47|Departures:|When a seat is free."),
  jornal=("Ônibus some na tempestade|14 de agosto de 1987|O último ônibus da linha 7 não chegou à garagem na noite de ontem. Havia sete passageiros a bordo.|O carro foi visto pela última vez perto da represa, às 23:47, debaixo de chuva forte. Não há marcas na estrada.|O motorista, Anselmo, trabalhava na empresa havia vinte anos. Colegas dizem que ele tinha brigado com a filha naquela tarde.", "Bus vanishes in storm|August 14, 1987|The last bus on line 7 never reached the garage last night. Seven passengers were aboard.|It was last seen near the reservoir at 23:47, in heavy rain. There are no marks on the road.|The driver, Anselmo, had been with the company for twenty years. Coworkers say he had a fight with his daughter that afternoon."),
  bilhete=("Para quem descer depois de mim|Eles eram gente. Desceram do ônibus, como nós. Ficaram tempo demais.|O alto só observa. Se ele abrir o rosto, corre.|O da água não sai da água.|Os outros chegam perto quando você vira as costas.|A câmera mostra o que eles escondem. Quando o celular chiar, tem alguém ali.|Eu vou tentar a floresta amanhã. Se é que aqui tem amanhã.", "To whoever gets off after me|They used to be people. They got off the bus, like us. They stayed too long.|The tall one only watches. If it opens its face, run.|The one in the water won't leave the water.|The others get closer when you turn your back.|The camera shows what they hide. When your phone hisses, someone is there.|I'll try the forest tomorrow. If there is a tomorrow here."),
  foto=("Atrás de uma fotografia|A foto mostra esta mesma casa, a parede do fundo. Não tem nada nela.|No verso, a lápis:|ESCREVI NA PAREDE. ELES NÃO CONSEGUEM LER. SÓ A CÂMERA CONSEGUE.", "Back of a photograph|The photo shows this very house, the back wall. There is nothing on it.|On the back, in pencil:|I WROTE IT ON THE WALL. THEY CAN'T READ IT. ONLY THE CAMERA CAN."),
  igreja=("Livro de presença|Domingo . . . 41 pessoas|Domingo . . . 26 pessoas|Domingo . . . 9 pessoas|Domingo . . . 1 pessoa|Domingo . . . 1 pessoa, e ela não sabia as músicas.", "Attendance book|Sunday . . . 41 people|Sunday . . . 26 people|Sunday . . . 9 people|Sunday . . . 1 person|Sunday . . . 1 person, and they didn't know the songs."),
  cinema=("Programação|Hoje, em sessão única:|A SUA VIDA ATÉ AS 23:47|Todos os lugares já estão ocupados. Por favor, não acenda a luz durante a sessão.", "Now showing|Tonight, one session only:|YOUR LIFE UNTIL 23:47|All seats are taken. Please do not turn on any light during the show."),
  ficha1=("Ficha de entrada 0031|Chegou: 23:47|Como: de ônibus|Motivo: discutiu com o marido e saiu sem as chaves.|Observação: pergunta toda hora se o ônibus já voltou.|Observação: parou de perguntar.", "Admission form 0031|Arrived: 23:47|How: by bus|Reason: argued with her husband and left without her keys.|Note: keeps asking whether the bus is back.|Note: stopped asking."),
  ficha2=("Ficha de entrada 0112|Chegou: 23:47|Como: de ônibus|Motivo: brigou com o pai. Disse que nunca mais voltaria.|Observação: o rosto está ficando difícil de lembrar. Tirar outra foto.|Observação: a foto também.", "Admission form 0112|Arrived: 23:47|How: by bus|Reason: fought with his father. Said he would never come back.|Note: his face is getting hard to remember. Take another picture.|Note: the picture too."),
  ficha3=("Aviso à equipe|Não digam a eles que horas são.|Não digam a eles que o ônibus só passa quando falta alguém.|Se alguém receber uma ligação de casa, deixem atender. É raro. É o único jeito que a gente viu de o relógio andar.", "Staff notice|Do not tell them what time it is.|Do not tell them the bus only comes when someone is missing.|If anyone gets a call from home, let them answer. It is rare. It is the only way we have ever seen the clock move."),
  hoje=("Ficha de entrada 0747|Chegou: 23:47, hoje|Como: de ônibus|Motivo: brigou com a mãe.|Observação: está lendo esta ficha agora.|Observação: não olhou para a porta ainda.", "Admission form 0747|Arrived: 23:47, today|How: by bus|Reason: had a fight with their mother.|Note: is reading this form right now.|Note: has not looked at the door yet."),
  mapa=("Mapa rabiscado|Atravessa o trilho e entra na mata. Amarrei fita vermelha nas árvores.|Depois a fita acabou. Pintei setas, mas elas somem. Pela câmera ainda dá pra ver.|No fim tem um alçapão, embaixo de uma lâmpada. É de lá que o ônibus sai.|Ele não anda se você estiver olhando. O flash espanta ele por um tempo.", "Scribbled map|Cross the tracks and go into the woods. I tied red ribbons to the trees.|Then I ran out of ribbon. I painted arrows, but they fade. You can still see them through the camera.|At the end there's a hatch, under a lamp. That's where the bus comes from.|It won't move while you're looking. The flash scares it off for a while."),
  registro=("Registro de viagem|Viação Sete Além, carro 007|13 de agosto de 1987|Motorista: Anselmo|Passageiros: sete, além do motorista.|Saída: 22:50|Chegada: 23:47 (riscado)|23:47 (riscado)|23:47 (riscado)", "Trip record|Sete Além Bus Company, bus 007|August 13, 1987|Driver: Anselmo|Passengers: seven, beyond the driver.|Departure: 22:50|Arrival: 23:47 (crossed out)|23:47 (crossed out)|23:47 (crossed out)"),
  carta=("Carta na mochila amarela|Pai,|eu falei que ia embora e nunca mais ia voltar. Era mentira.|Peguei a sua linha de propósito. Vou ficar quietinha no fundo até o ponto final, e aí a gente volta pra casa junto.|Desculpa pelo que eu disse.|Lia", "Letter in the yellow backpack|Dad,|I said I was leaving and never coming back. That was a lie.|I took your line on purpose. I'll sit quietly in the back until the last stop, and then we'll go home together.|I'm sorry for what I said.|Lia"),
  retrato=("Um retrato no meu quarto|Sou eu e a minha mãe, na porta de casa.|O rosto dela está certo.|O meu está raspado.|Embaixo, com a minha letra:|NÃO TEM NINGUÉM TE ESPERANDO. FICA.", "A picture in my room|It's me and my mom, at our front door.|Her face is right.|Mine has been scraped off.|Below, in my own handwriting:|NOBODY IS WAITING FOR YOU. STAY."))
g("letreiro.setealem", hospital=("HOSPITAL", "HOSPITAL"), pronto=("PRONTO-SOCORRO 24H", "EMERGENCY 24H"), cinema=("CINE ALÉM", "BEYOND CINEMA"), filme=("HOJE: VOCÊ", "TONIGHT: YOU"), estacao=("ESTAÇÃO SETE ALÉM", "SETE ALÉM STATION"), posto=("POSTO 23:47", "23:47 GAS"), loja=("LOJA", "SHOP"), garagem=("VIAÇÃO SETE ALÉM", "SETE ALÉM BUS CO."), bar=("BAR DO ZÉ", "ZE'S BAR"), farmacia=("FARMÁCIA", "PHARMACY"), mercado=("MERCADO", "MARKET"), hotel=("HOTEL", "HOTEL"), escola=("ESCOLA", "SCHOOL"), igreja=("AQUI ELE NÃO OUVE", "HE CAN'T HEAR US HERE"))
g("marca.setealem", parede=("A CHAVE ESTÁ|NO FIM DO PÍER", "THE KEY IS AT|THE END OF THE PIER"), rua=("ELE VOLTA QUANDO|FALTA ALGUÉM", "IT COMES BACK WHEN|SOMEONE IS MISSING"), igreja=("NÓS ÉRAMOS|QUARENTA E UM", "THERE WERE|FORTY-ONE OF US"), hospital=("NÃO DURMA AQUI", "DON'T SLEEP HERE"), espelho=("ESSE NÃO É VOCÊ", "THAT'S NOT YOU"), garagem=("ELE SÓ OLHOU PRA TRÁS|UMA VEZ", "HE ONLY LOOKED BACK|ONCE"), cinema=("LIGA PRA ELA", "CALL HER"), seta_e=("<<<", "<<<"), seta_d=(">>>", ">>>"), seta_o=(">>>", ">>>"))
g("radio.setealem", **{"1": ("\"...se alguém viu, por favor... saiu de casa às onze e meia... diz que a mãe pede desculpa...\"", "\"...if anyone has seen them, please... left home at half past eleven... tell them their mom is sorry...\""), "2": ("\"...aqui é do hospital, no centro... guardamos o registro de todo mundo que desceu... se alguém ainda lembra o próprio nome, venha...\"", "\"...this is the hospital, downtown... we keep a record of everyone who got off... if you still remember your own name, come...\""), "3": ("\"...carro sete para a garagem... sete passageiros... não, oito. Tem alguém ouvindo a gente. Está atrás do balcão.\"", "\"...bus seven to garage... seven passengers... no, eight. Someone is listening to us. Behind the counter.\""), "chiado": ("(só chiado)", "(just static)"), "dica": ("Arraste o mouse ou use A e D. Pare quando a voz ficar limpa.", "Drag the mouse or use A and D. Stop when the voice is clear.")})
g("escolha.setealem", titulo=("O motorista espera, com a porta aberta.", "The driver waits, with the door open."), sentar=("Sentar no lugar vazio", "Take the empty seat"), carta=("Entregar a carta da Lia", "Give him Lia's letter"), carta_falta=("Falar dos passageiros (fotos: %s de 7)", "Talk about the passengers (photos: %s of 7)"), nao=("Não subir", "Don't get on"))
g("final.setealem", novo=("O ônibus parte às 23:47.|Numa rua qualquer, alguém bate a porta de casa.|Tem um passageiro novo na janela. Ele já não lembra o próprio nome.", "The bus leaves at 23:47.|On some street, someone slams their front door.|There is a new passenger at the window. They no longer remember their own name."), volta=("Você dormiu até o meio-dia. Ela não te acordou.|Ninguém na cidade conhece a linha 007.|Mas às vezes, às 23:47, um ônibus passa devagar pela sua rua.", "You slept until noon. She didn't wake you.|Nobody in town has heard of line 007.|But sometimes, at 23:47, a bus rolls slowly down your street."), verdade=("Na manhã seguinte, a represa baixou.|Acharam o ônibus. Os sete tiveram nome, flores e despedida.|A linha 007 nunca mais passou.", "The next morning, the reservoir went down.|They found the bus. The seven got their names, flowers and a goodbye.|Line 007 never ran again."),
  finais=("Finais vistos: %s de 3", "Endings seen: %s of 3"), sair=("Esc para voltar ao menu", "Esc to return to the menu"), creditos=("Sete Além: A Última Viagem|Criado por Felipe S.V", "Beyond Seven: The Last Ride|Created by Felipe S.V"))
g("final.setealem.nome", novo=("O Novo Passageiro", "The New Passenger"), volta=("A Volta", "The Way Home"), verdade=("A Verdade", "The Truth"))
g("celular.setealem", mensagens=("Mensagens", "Messages"), notas=("Papéis", "Papers"), mapa=("Mapa", "Map"), fotos=("Fotos", "Photos"), ajuda=("Ajuda", "Help"), sem_mensagens=("Nenhuma mensagem.", "No messages."), sem_notas=("Nada guardado ainda.", "Nothing saved yet."), sem_fotos=("Aperte R para abrir a câmera e clique para tirar uma foto.", "Press R to open the camera and click to take a photo."), sete=("Os sete de 1987: %s/7", "The seven of 1987: %s/7"), mapa_casa=("Sua rua", "Your street"), mapa_nada=("Nenhuma estrada encontrada neste local.", "No road found at this location."),
  texto_ajuda=("%s  liga e desliga a lanterna. Ela gasta pilha. Tem pilhas espalhadas por aí.|%s  abre a câmera. Ela vê no escuro e mostra o que os olhos não veem. O clique tira a foto.|Botão direito  mexe nas coisas que brilham.|Quando o celular chiar, tem alguém por perto.|Se algo correr atrás de você, corra: aperte duas vezes para a frente.", "%s  toggles the flashlight. It drains batteries. There are more around.|%s  opens the camera. It sees in the dark and shows what eyes can't. Click to take a photo.|Right click  uses things that glow.|When the phone hisses, someone is near.|If something chases you, run: double-tap forward."))
g("lugar.setealem", parada=("Parada", "Bus stop"), posto=("Posto", "Gas"), vila=("Vila", "Village"), lago=("Represa", "Reservoir"), centro=("Centro", "Downtown"), hospital=("Hospital", "Hospital"), cinema=("Cinema", "Cinema"), estacao=("Estação", "Station"), floresta=("Floresta", "Forest"))
g("tela.setealem", camera=("Clique para fotografar    R para fechar", "Click to take a photo    R to close"), achou=("Passageiro encontrado: %s de 7", "Passenger found: %s of 7"), botao_direito=("Botão direito", "Right click"), fechar=("Clique para fechar", "Click to close"), sinal=("4G", "4G"), pular=("Espaço para pular", "Space to skip"), sem_sinal=("Sem sinal", "No signal"))
g("tela.setealem.tecla", lanterna=("Lanterna", "Flashlight"), camera=("Câmera do celular", "Phone camera"), celular=("Celular", "Phone"), lugar=("Trocar de lugar", "Change seats"))
g("tela.setealem.menu", titulo=("Sete Além", "Beyond Seven"), subtitulo=("A ÚLTIMA VIAGEM", "THE LAST RIDE"), continuar=("Continuar", "Continue"), novo=("Novo jogo", "New game"), nao=("Não, voltar", "No, go back"), sim=("Sim, começar de novo", "Yes, start over"), certeza=("Começar de novo apaga o seu progresso. Tem certeza?", "Starting over erases your progress. Are you sure?"), fones=("Melhor com fones de ouvido e no escuro.", "Best with headphones, in the dark."))
g("key.setealem", lanterna=("Lanterna", "Flashlight"), camera=("Câmera do celular", "Phone camera"))
T["itemGroup.setealem"] = ("Sete Além", "Sete Além"); T["item.setealem.lanterna"] = ("Lanterna", "Flashlight"); T["entity.setealem.onibus"] = ("Ônibus", "Bus"); T["entity.setealem.vulto"] = ("Alguém", "Someone")

L = R / "src/main/resources/assets/setealem/lang"; L.mkdir(parents=True, exist_ok=True)
for i, n in ((0, "pt_br"), (1, "en_us")):
    (L / f"{n}.json").write_text(json.dumps({k: v[i] for k, v in T.items()}, ensure_ascii=False, indent=1), "utf8")
# confere
J = R / "src/main/java/setealem"; rot = (J / "Roteiro.java").read_text("utf8"); his = (J / "Historia.java").read_text("utf8")
falas = {c for m in re.findall(r"(?:falar|comentar)\(([^;]*)\);", rot + his) for c in re.findall(r'"([a-z_0-9]+)"', m)} - {"volta"}
falta = [f for f in falas if f"{F}.{f}" not in T and not f.endswith("_")]
usa = set(re.findall(r'documento\(j, "(\w+)"', rot)); falta += [d for d in usa if f"doc.setealem.{d}" not in T]
sons = set(json.loads((R / "src/main/resources/assets/setealem/sounds.json").read_text("utf8")))
todo = "".join(p.read_text("utf8") for p in J.rglob("*.java"))
usados = set(re.findall(r'(?:\bsom\(\w+, |somEm\([^;]*?, |tocar\(|quer\()"(\w+)"', todo))
print(len(T), "textos | faltam:", falta or "nenhum", "| falas sem uso:", sorted(k[len(F) + 1:] for k in T if k.startswith(F) and k[len(F) + 1:] not in falas and not re.match(r"foto_|doc_|atras", k[len(F) + 1:])), "| sons que nao existem:", usados - sons, "| sons sem uso:", sorted(sons - usados))
