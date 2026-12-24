---
section: cryptocurrency
order: 120
icon: jsc:server
---
# Staking Ethera

Staking is how Ethera's blocks are made after the Merge, and how ETA earns more ETA from the start ([](jsc:ethera)). A validator holds 32 ETA; a program on a computer, its validator client, signs for it once every epoch, and every epoch it signed it earns a little by its stake. Validators earn from the first day, as the real ones did before their Merge; from the Merge on they also make the blocks. With 32 ETA you run a validator of your own; with less, you join a staking pool.

> [!DEFINE] Validator
> 32 ETA staked from a wallet, with a key file that a validator client signs with.

> [!DEFINE] Epoch
> 32 slots of twelve seconds, about six minutes. Every epoch each active validator is judged: it signed, or it did not.

> [!DEFINE] Lightkeep
> Ethera's validator client: a program at the prompt that signs, in the background, for every validator key file its computer holds.

## A validator of your own

1. Switch the Crypto Wallet to ETA, and have at least 32 ETA in the wallet.
2. On the Staking tab, press New validator (32 ETA). The 32 ETA leave the wallet, and the key file, validator_1.key, is written beside the wallet's file.
3. Install Lightkeep on a computer of the Transition or later that stays on, a server in a rack is best. It runs on every system, and you get it as any program of the Transition: on a DVD from the abandoned buildings, from a Programmer, or from a Mirror ([](jsc:programs)). Put the key file in its Wallets folder or on a USB stick in it.
4. At its prompt, type lightkeep validator start.
5. Type lightkeep validator status. It shows each key: its balance, how it stands, its last duty and its uptime. It works when the key says active and its last duty says attested.

A new validator waits in the activation queue: four are let in every epoch. Active, it earns every epoch Lightkeep signed for it, and loses as much every epoch it did not, while its computer was off or Lightkeep stopped. Every four epochs, what it holds above 32 ETA is sent to the wallet, a staking reward.

The yearly rate falls as more is staked on the chain: 470 over the square root of the ETA staked, in percent, between 1% and 20%, and a little more for the blocks a validator makes after the Merge. The Staking tab and the Staking Panel show it.

> [!WARNING]
> Never run one key on two machines. A copy of the key file is a second signer: the same key signing from two computers in one epoch is slashed. One ETA is burnt, the validator stops earning, and it leaves the chain 36 world days later with what is left.

```command
id: jsc:command/linux/lightkeep
```

## Leaving

Select the validator on the Staking tab and press Exit validator. It joins the exit queue, four an epoch, and goes on signing until it is out; a world day after, its stake comes back to the wallet. Keep Lightkeep running until then, or it loses ETA while it waits.

## Staking pools

> [!DEFINE] Staking Pool
> A service on a rack server that stakes Ethera for many wallets together, and shares the rewards by what each put in.

> [!DEFINE] Staking Panel
> The program that shows the network's staking pools, their stakers and their validators.

Under 32 ETA, a staking pool stakes yours with others'. A Staking Pool is a service on a rack server: install it from the Transition on ([](jsc:network_services)). Every 32 ETA pooled becomes a validator that the pool's server signs for as long as it is up, and the rewards are shared by stake, less the pool's fee.

On the Staking tab, press Join a staking pool, pick the pool, type how much ETA to stake and press Stake. Leave pays you back from what the pool holds and has not staked yet; when that is not enough, the pool sends one of its validators to the exit queue, and pays you when its stake comes back.

The Staking Panel, by Blockwright, shows the network's pools from any desktop of the network. {{table}} shows its tabs.

Table: The Staking Panel's tabs

| Tab | What it shows |
| --- | --- |
| Pool | The pool's server, what is staked in it, its validators active, what it pools and has not staked yet, and the fees it earned. |
| Stakers | Each staker, what it staked, its share and what it earned. |
| Validators | Each of the pool's validators, its balance, how it stands, its uptime and its last epoch. |
| Settings | On the pool's own server only: its name, its fee from 0 to 100%, 10% at first, and the address the fee goes to. Without that address, the pool takes no fee. |

## If something goes wrong

> [!PROBLEM] Lightkeep says there are no validator key files here.
> Put the key file, validator_1.key, in the computer's Wallets folder or on a USB stick in it. The Crypto Wallet writes it beside the wallet that staked.

> [!PROBLEM] A validator stays Waiting.
> It waits in the activation queue, four an epoch. The Staking tab says how many are ahead of it.

> [!PROBLEM] A validator was slashed.
> Its key ran on two computers in one epoch. Keep one copy of each key file signing. To move a validator to another computer, stop Lightkeep on the first and wait for the next epoch before starting it on the second.

> [!PROBLEM] The Crypto Wallet says staking is Ethera's.
> Press ETA at the top right of the wallet.

> [!SEE] jsc:ethera, jsc:teracoin, jsc:network_services
