---
section: quantum_computing
order: 30
icon: jsc:qpu_peregrine
---
# Quizkit, and the wallets it opens

Quizkit is IMB's toolkit for quantum computers, a tool for the prompt. It shows your network's quantum computers, what they are on, and it runs the one program people buy the big ones for: Shor's algorithm, which finds the key of a wallet. Every system installs it from the Mirrors by its name, quizkit, on an Exa computer ([](jsc:programs)). To look at your quantum computer you need nothing more; to open a wallet you need one of the two biggest processors ([](jsc:quantum_computer)).

Table: Quizkit at the prompt

| Command | What it does |
| --- | --- |
| quizkit backends | Lists the network's quantum computers: their names, qubits and gates, how each stands, and how many problems it holds. |
| quizkit jobs | Lists the problems they are on, and how far each is. |
| quizkit shor ADDRESS | Searches for the key of the wallet at that address. |

```command
id: jsc:command/linux/quizkit
```

> [!DEFINE] Public key
> The half of a wallet's key anybody may see. An address is made from it but does not show it. The first time the wallet spends, the chain has to show it, to check the signature.

## Shor's algorithm

From a public key, no processor finds the private one, in any time that matters. A quantum computer of enough logical qubits does. For a Teracoin or an Ethera wallet that takes 2,330 of them and 2.5 billion gates, so an IMB Blue Jay falls just short and an IMB Peregrine or an IMB Albatross does it.

Type `quizkit shor` and the address. The network logs a **CRACK**, and the processor is on it for ten minutes on a Peregrine and three minutes on an Albatross; the planners' searches go ahead of it, and it goes on after them. Keep the computer you typed on switched on: when the key is found, Quizkit saves it there as a wallet's file, and the Crypto Wallet opens it as any other ([](jsc:teracoin)).

It cannot start from nothing. A wallet that never spent has no public key on the chain, and a wallet that signs with ML-DSA has one that is of no use.

## Keeping yours safe

- **A wallet that only received is safe.** Keep your savings in one that never spends.
- **Once it has spent, move the rest.** The Crypto Wallet's Wallets tab says Exposed beside a wallet whose public key is on the chain.
- **From the Exa, make wallets that sign with ML-DSA.** On an Exa computer, New wallet offers it, already ticked. The address starts with `trc1z`, it costs nothing more, and it may spend as often as you like.

> [!NOTE]
> A server may switch these searches off in its settings, under Teracoin. Quizkit then says so.

## If something goes wrong

> [!PROBLEM] Quizkit says it takes 2,330 logical qubits.
> No quantum computer of your network has a processor that big. Hang an IMB Peregrine or an IMB Albatross in its chandelier.

> [!PROBLEM] Quizkit says the wallet never spent anything.
> Its public key is not on the chain, so there is nothing to start from. It will be once the wallet spends for the first time.

> [!PROBLEM] The search is gone from the jobs, and no wallet's file came.
> The computer that asked was switched off, or the search was called off in the log. Ask again.

> [!SEE] jsc:quantum_computer, jsc:teracoin, jsc:ethera
