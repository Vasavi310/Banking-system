import React, {useState} from 'react';
import axios from 'axios';

const API = 'http://localhost:8080/api/banking';

export default function App() {
  const [message, setMessage] = useState('');
  const [account, setAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [accountNo, setAccountNo] = useState('');
  const [amount, setAmount] = useState('');
  const [form, setForm] = useState({holderName:'', initialDeposit:''});
  const [transfer, setTransfer] = useState({fromAccount:'', toAccount:'', amount:''});

  const showError = e => setMessage(e.response?.data?.message || e.message);

  async function createAccount(e) {
    e.preventDefault();
    try {
      const r = await axios.post(`${API}/accounts`, {...form, initialDeposit:Number(form.initialDeposit||0)});
      setAccount(r.data); setAccountNo(r.data.accountNumber); setMessage('Account created successfully');
    } catch(e){showError(e)}
  }

  async function findAccount() {
    try { const r=await axios.get(`${API}/accounts/${accountNo}`); setAccount(r.data); setMessage('Account loaded'); }
    catch(e){showError(e)}
  }

  async function money(type) {
    try {
      const r=await axios.post(`${API}/accounts/${accountNo}/${type}`, {amount:Number(amount)});
      setAccount(r.data); setAmount(''); setMessage(`${type} successful`);
    } catch(e){showError(e)}
  }

  async function balance() {
    try { const r=await axios.get(`${API}/accounts/${accountNo}/balance`); setMessage(`Current balance: ₹${r.data.balance}`); }
    catch(e){showError(e)}
  }

  async function loadTransactions() {
    try { const r=await axios.get(`${API}/accounts/${accountNo}/transactions`); setTransactions(r.data); setMessage('Transaction history loaded'); }
    catch(e){showError(e)}
  }

  async function doTransfer(e) {
    e.preventDefault();
    try {
      await axios.post(`${API}/transfer`, {...transfer, amount:Number(transfer.amount)});
      setTransfer({fromAccount:'',toAccount:'',amount:''}); setMessage('Transfer successful');
    } catch(e){showError(e)}
  }

  return <div className="page">
    <header><h1>🏦 Banking System</h1><p>Full Stack Hands-On Practice</p></header>

    <section className="card">
      <h2>Create Account</h2>
      <form onSubmit={createAccount}>
        <input placeholder="Holder name" value={form.holderName} onChange={e=>setForm({...form,holderName:e.target.value})} required/>
        <input type="number" min="0" step="0.01" placeholder="Initial deposit" value={form.initialDeposit} onChange={e=>setForm({...form,initialDeposit:e.target.value})}/>
        <button>Create Account</button>
      </form>
    </section>

    <section className="card">
      <h2>Account Operations</h2>
      <input placeholder="Account number" value={accountNo} onChange={e=>setAccountNo(e.target.value)}/>
      <div className="row">
        <button onClick={findAccount}>Find Account</button>
        <button onClick={balance}>Check Balance</button>
        <button onClick={loadTransactions}>Transaction History</button>
      </div>
      {account && <div className="account">
        <b>{account.holderName}</b><span>Account: {account.accountNumber}</span><strong>₹{account.balance}</strong>
      </div>}
      <div className="row">
        <input type="number" min="0.01" step="0.01" placeholder="Amount" value={amount} onChange={e=>setAmount(e.target.value)}/>
        <button onClick={()=>money('deposit')}>Deposit</button>
        <button onClick={()=>money('withdraw')}>Withdraw</button>
      </div>
    </section>

    <section className="card">
      <h2>Transfer Money</h2>
      <form onSubmit={doTransfer}>
        <input placeholder="From account" value={transfer.fromAccount} onChange={e=>setTransfer({...transfer,fromAccount:e.target.value})} required/>
        <input placeholder="To account" value={transfer.toAccount} onChange={e=>setTransfer({...transfer,toAccount:e.target.value})} required/>
        <input type="number" min="0.01" step="0.01" placeholder="Amount" value={transfer.amount} onChange={e=>setTransfer({...transfer,amount:e.target.value})} required/>
        <button>Transfer</button>
      </form>
    </section>

    {message && <div className="message">{message}</div>}

    <section className="card">
      <h2>Transactions</h2>
      {transactions.length===0 ? <p>No transactions loaded.</p> :
      <table><thead><tr><th>Type</th><th>Amount</th><th>Description</th><th>Time</th></tr></thead>
      <tbody>{transactions.map(t=><tr key={t.id}><td>{t.type}</td><td>₹{t.amount}</td><td>{t.description}</td><td>{new Date(t.transactionTime).toLocaleString()}</td></tr>)}</tbody></table>}
    </section>
  </div>
}
